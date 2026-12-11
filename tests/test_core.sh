#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
javac -encoding UTF-8 -d "$TMP" app/src/main/java/br/aura/superai/NeuralCore.java app/src/main/java/br/aura/superai/ModelCatalog.java tests/CoreTest.java tests/CatalogTest.java
java -cp "$TMP" br.aura.superai.CoreTest
java -cp "$TMP" br.aura.superai.CatalogTest
