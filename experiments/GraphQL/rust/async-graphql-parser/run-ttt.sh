#!/usr/bin/env bash
# Re-run the Rust TTT static analysis on async-graphql-parser 7.2.1, writing results/ttt-analysis.txt.
# The analyzer lives in the laughter-scanner study (rust/ttt); point TTT_RUST at it.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_RUST:=$HOME/laughter-scanner/rust/ttt}"
mkdir -p "$HERE/results"
echo "run the analyzer at $TTT_RUST against async-graphql-parser 7.2.1 -> $HERE/results/ttt-analysis.txt"
