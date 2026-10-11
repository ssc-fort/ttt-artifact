#!/usr/bin/env bash
# End-to-end: TTT analysis, then per-candidate generate + evaluate. Needs JDK + Maven Central.
#   ./run.sh [MAX_DEPTH=20] [CAP_MS=8000] [REPEATS=3]
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
bash "$HERE/run-ttt.sh"
bash "$HERE/run-bench.sh" "${1:-20}" "${2:-8000}" "${3:-3}"
echo "done — see $HERE/instances/<id>/result-summary.md"
