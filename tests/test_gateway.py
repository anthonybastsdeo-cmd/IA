import unittest
from unittest.mock import patch
from server.gateway import catalog, Budget, moderated

def spec(name):
    return dict(id=name,self_hosted=True,teen_eligible=True,zero_cost=True,license_reviewed=True)
class GatewayTest(unittest.TestCase):
    def test_explicit_local_only(self):
        config=[spec("selfhost/a"),spec("openrouter/free"),spec("auto"),spec("selfhost/missing"),dict(spec("selfhost/b"),teen_eligible=False)]
        self.assertEqual([x["id"] for x in catalog(config,{"selfhost/a","openrouter/free","auto","selfhost/b"})],["selfhost/a"])
    def test_cap(self):
        rows=[spec("selfhost/"+str(i)) for i in range(110)]
        self.assertEqual(len(catalog(rows+rows,{x["id"] for x in rows})),100)
    def test_fail_closed(self):
        with patch("server.gateway.request_json",side_effect=OSError):self.assertFalse(moderated("test","input","test"))
        with patch("server.gateway.request_json",return_value={"allow":"true"}):self.assertFalse(moderated("test","output","test"))
        with patch("server.gateway.request_json",return_value={"allow":True}):self.assertTrue(moderated("test","health",""))
    def test_quota(self):
        b=Budget(2);self.assertTrue(b.take());self.assertTrue(b.take());self.assertFalse(b.take())
if __name__=="__main__":unittest.main()
