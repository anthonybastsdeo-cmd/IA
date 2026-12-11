#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash tests/test_core.sh
python3 -m unittest discover -s tests -v
gradle --no-daemon :app:assembleDebug
