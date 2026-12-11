"""Read-only checks for an authorized AURA Cloud operator.
Run from the project directory: python3 -m server.preflight
Does not start services, change configuration, send user prompts, or print secrets.
"""
import json
import os
from pathlib import Path
from server.gateway import request_json, catalog, moderated

def main():
    checks = {}
    user = os.environ.get("AURA_USER", "")
    password = os.environ.get("AURA_PASSWORD", "")
    omni = os.environ.get("OMNIROUTE_API_KEY", "")
    mod = os.environ.get("AURA_MODERATION_KEY", "")
    checks["account_configured"] = bool(user and ":" not in user and len(password) >= 16)
    checks["router_credential_present"] = bool(omni)
    checks["moderation_credential_present"] = bool(mod)
    config = []
    try:
        config = json.loads(Path(os.environ.get("AURA_MODELS_FILE", "models.json")).read_text(encoding="utf-8"))
        checks["allowlist_valid"] = isinstance(config, list)
    except (OSError, ValueError):
        checks["allowlist_valid"] = False
    installed = set()
    try:
        if not omni:
            raise ValueError()
        response = request_json("http://127.0.0.1:20128/v1/models", omni, timeout=10)
        installed = {m["id"] for m in response["data"] if isinstance(m.get("id"), str)}
        checks["router_catalog_reachable"] = True
    except Exception:
        checks["router_catalog_reachable"] = False
    checks["moderation_health"] = bool(mod and moderated(mod, "health", ""))
    approved = catalog(config, installed) if checks["allowlist_valid"] else []
    checks["approved_model_count"] = len(approved)
    checks["ready_for_private_integration_test"] = all(v is True for k,v in checks.items() if k != "approved_model_count") and bool(approved)
    print(json.dumps(checks, indent=2))
    print("A green preflight does not establish safety, license compliance, HTTPS readiness or successful inference. Independent review is still mandatory.")
    return 0 if checks["ready_for_private_integration_test"] else 1

if __name__ == "__main__":
    raise SystemExit(main())
