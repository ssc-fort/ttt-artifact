#!/usr/bin/env bash
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_RUST:=$HOME/laughter-scanner/rust/ttt}"
echo "run the analyzer at $TTT_RUST against sxd-xpath 0.4.2 -> $HERE/results/ttt-analysis.txt"
