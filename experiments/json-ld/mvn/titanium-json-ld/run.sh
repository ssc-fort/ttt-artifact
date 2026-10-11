#!/usr/bin/env bash
#
# End-to-end JSON-LD experiment:
#   (1) run the TTT analysis on titanium-json-ld -> results/{ttt-analysis.txt, findings.json}
#   (2) for every candidate, generate g(n) and evaluate it with the harness
#       -> instances/<id>/{analysis/harness.csv, analysis/verdict.txt}
#
# Requires a JDK + Maven with Maven Central access.
#   ./run.sh [MAX_DEPTH=20] [CAP_MS=8000] [REPEATS=3]
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAX="${1:-20}"; CAP="${2:-8000}"; REPEATS="${3:-3}"

bash "$HERE/run-ttt.sh"
bash "$HERE/run-bench.sh" "$MAX" "$CAP" "$REPEATS"

echo
echo "=== done ==="
echo "root analysis : $HERE/results/{ttt-analysis.txt, findings.json, JSONLD-CANDIDATES.md}"
echo "per instance  : $HERE/instances/<id>/result-summary.md  (+ analysis/, input/, pov/)"
