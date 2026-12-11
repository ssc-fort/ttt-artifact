#!/usr/bin/env bash
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_RUST:=$HOME/laughter-scanner/rust/ttt}"
echo "run the analyzer at $TTT_RUST against rmp-serde 1.3.1 -> $HERE/results/ttt-analysis.txt"
