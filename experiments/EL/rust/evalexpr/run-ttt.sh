#!/usr/bin/env bash
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_RUST:=$HOME/laughter-scanner/rust/ttt}"
echo "run the analyzer at $TTT_RUST against evalexpr 14.0.0 -> $HERE/results/ttt-analysis.txt"
