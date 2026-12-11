#!/usr/bin/env bash
# Step 2 — evaluate: sweep each candidate with jackson-dataformat-smile under the harness.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; ROOT="$(cd "$HERE/../../../.." && pwd)"
MAX="${1:-20}"; CAP="${2:-8000}"; REPEATS="${3:-3}"
( cd "$ROOT/ttt/mvn" && mvn -q -DskipTests install )
mvn -f "$HERE/bench/pom.xml" -q compile exec:java -Dexec.args="$MAX $CAP $REPEATS $HERE"
echo "per-instance results -> $HERE/instances/<id>/analysis/{harness.csv,verdict.txt}"
