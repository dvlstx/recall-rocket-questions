#!/usr/bin/env bash
# Runs both checks on the feed. Use from the question-feed folder:  bash tools/check.sh
set -e
cd "$(dirname "$0")/.."
python3 tools/validate.py
OUT=$(mktemp -d)
javac -nowarn -d "$OUT" $(find tools/checker/src -name "*.java")
java -cp "$OUT" PackCheck tools/checker/content.json feed/index.json
rm -rf "$OUT"
node tools/webcheck.js
