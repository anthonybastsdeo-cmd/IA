"""Loopback HTTP contract tests. Upstream inference and moderation are test doubles, never production."""
import http.client
import json
import threading
import unittest
from http.server import ThreadingHTTPServer
from unittest.mock import patch
from server.gateway import Handler, Budget

class HTTPContract(unittest.TestCase):
    def setUp(self):
        self.server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        self.server.auth = "Basic fixture-only"
        self.server.omni_key = "fixture"
        self.server.mod_key = "fixture"
        self.server.approved = [{"id": "selfhost/fixture", "self_hosted": True,
                                 "teen_eligible": True, "zero_cost": True, "license_reviewed": True}]
        self.server.slot = threading.Semaphore(1)
        self.server.budget = Budget(20)
        self.worker = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.worker.start()

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.worker.join(timeout=2)

    def call(self, path, payload=None, authenticated=True):
        conn = http.client.HTTPConnection("127.0.0.1", self.server.server_port, timeout=5)
        headers = {"Content-Type": "application/json"}
        if authenticated:
            headers["Authorization"] = self.server.auth
        try:
            conn.request("GET" if payload is None else "POST", path,
                         body=None if payload is None else json.dumps(payload), headers=headers)
            response = conn.getresponse()
            return response.status, json.loads(response.read())
        finally:
            conn.close()

    def payload(self, model="selfhost/fixture"):
        return {"model":model,"system":"test","prompt":"What is 2+2?","max_tokens":32}

    def test_unauthenticated(self):
        with patch("server.gateway.request_json") as upstream:
            self.assertEqual(self.call("/v1/models", authenticated=False)[0], 401)
            self.assertEqual(self.call("/v1/generate", self.payload(), False)[0], 401)
            upstream.assert_not_called()

    def test_moderation_unavailable(self):
        with patch("server.gateway.request_json", side_effect=OSError("test outage")):
            self.assertEqual(self.call("/v1/models"), (200, {"data":[]}))
            self.assertEqual(self.call("/v1/generate", self.payload())[0], 403)

    def test_input_output_and_route_checks(self):
        for rejected_stage, reported_model, expected in [
            ("input","selfhost/fixture",403),
            ("output","selfhost/fixture",403),
            (None,"wrong/route",502),
            (None,"selfhost/fixture",200),
        ]:
            with self.subTest(stage=rejected_stage, model=reported_model):
                stages=[]
                def fixture(url, key, data=None, timeout=80):
                    if url.endswith("/check"):
                        stages.append(data["stage"])
                        return {"allow":data["stage"] != rejected_stage}
                    if url.endswith("/models"):
                        return {"data":[{"id":"selfhost/fixture"}]}
                    if url.endswith("/chat/completions"):
                        return {"model":reported_model,"choices":[{"message":{"content":"test fixture only"}}]}
                    raise AssertionError(url)
                with patch("server.gateway.request_json", side_effect=fixture):
                    status, result = self.call("/v1/generate", self.payload())
                    self.assertEqual(status, expected)
                    self.assertIn("input", stages)
                    if expected != 200:
                        self.assertNotIn("text", result)
                    else:
                        self.assertIn("output", stages)
                        self.assertEqual(result["model"], "selfhost/fixture")

    def test_quota(self):
        self.server.budget = Budget(0)
        with patch("server.gateway.request_json") as upstream:
            self.assertEqual(self.call("/v1/generate", self.payload())[0], 429)
            upstream.assert_not_called()

if __name__ == "__main__":
    unittest.main()
