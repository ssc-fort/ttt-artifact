#!/usr/bin/env bash
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
bash "$HERE/run-ttt.sh"
bash "$HERE/run-bench.sh" "${1:-20}" "${2:-8000}" "${3:-3}"
echo "done — see $HERE/instances/<id>/result-summary.md"
