#!/usr/bin/env bash
#
# Step 3 — evaluate: sweep g(n) for n = 1..MAX, parse each with POI under the harness, and
# classify cost growth (the metamorphic oracle). Writes results/poi-nested.csv and poi-flat.csv.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"
MAX="${1:-20}"; CAP="${2:-8000}"; REPEATS="${3:-3}"

echo "installing the analyzer into the local repo (provides harness classes)…"
( cd "$ROOT/ttt/mvn" && mvn -q -DskipTests install )

echo "running the POI sweep (depths 1..$MAX, cap ${CAP}ms, $REPEATS repeats)…"
# Bench writes each workload's artifacts into instances/<id>/{analysis,input}.
mvn -f "$HERE/bench/pom.xml" -q compile exec:java -Dexec.args="$MAX $CAP $REPEATS $HERE"

echo
echo "per-instance results -> $HERE/instances/<id>/analysis/{harness.csv,verdict.txt}"
echo "sample inputs        -> $HERE/instances/<id>/input/"
