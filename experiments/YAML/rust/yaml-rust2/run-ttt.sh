#!/usr/bin/env bash
# Re-run the Rust TTT static analysis on yaml-rust2 0.13.2, writing results/ttt-analysis.txt.
# The analyzer lives in the laughter-scanner study (rust/ttt); point TTT_RUST at it.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_RUST:=$HOME/laughter-scanner/rust/ttt}"
mkdir -p "$HERE/results"
echo "run the analyzer at $TTT_RUST against yaml-rust2 0.13.2 -> $HERE/results/ttt-analysis.txt"
