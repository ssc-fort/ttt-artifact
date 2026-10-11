#!/usr/bin/env bash
#
# End-to-end POI experiment:
#   (1) run the TTT analysis ONCE at the root  -> results/{ttt-analysis.txt, findings.json}
#   (2) for every TTT instance, generate g(n) and evaluate it with the harness
#       -> instances/<id>/{analysis/harness.csv, analysis/verdict.txt, input/<sample>}
#
# Requires a JDK + Maven with Maven Central access.
#   ./run.sh [MAX_DEPTH=20] [CAP_MS=8000] [REPEATS=3]
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAX="${1:-20}"; CAP="${2:-8000}"; REPEATS="${3:-3}"

bash "$HERE/run-ttt.sh"                       # root analysis
bash "$HERE/run-bench.sh" "$MAX" "$CAP" "$REPEATS"   # per-instance generate + evaluate

echo
echo "=== done ==="
echo "root analysis : $HERE/results/{ttt-analysis.txt, findings.json, TTT-POI-CANDIDATES.md}"
echo "per instance  : $HERE/instances/<id>/result-summary.md  (+ analysis/, input/, pov/)"
echo
echo "Optional: ./gen-inputs.sh $MAX  exports the full docx control inputs to results/inputs/."
