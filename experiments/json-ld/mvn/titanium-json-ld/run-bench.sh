#!/usr/bin/env bash
#
# Step 2 — evaluate: sweep g(n) for every candidate, expand/frame each with titanium under the
# harness, and classify cost growth. Writes instances/<id>/analysis/{harness.csv,verdict.txt}.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"
MAX="${1:-20}"; CAP="${2:-8000}"; REPEATS="${3:-3}"

echo "installing the analyzer into the local repo (provides harness classes)…"
( cd "$ROOT/ttt/mvn" && mvn -q -DskipTests install )

echo "running the JSON-LD sweep (depths 1..$MAX, cap ${CAP}ms, $REPEATS repeats)…"
mvn -f "$HERE/bench/pom.xml" -q compile exec:java -Dexec.args="$MAX $CAP $REPEATS $HERE"

echo
echo "per-instance results -> $HERE/instances/<id>/analysis/{harness.csv,verdict.txt}"
