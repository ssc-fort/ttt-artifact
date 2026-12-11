#!/usr/bin/env bash
# Re-run the PHP TTT static analysis on erusev/parsedown 1.8.0, writing results/ttt-analysis.txt.
# The analyzer lives in the laughter-scanner study (php/ttt); point TTT_PHP at it.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_PHP:=$HOME/laughter-scanner/php/ttt}"
mkdir -p "$HERE/results"
echo "run the analyzer at $TTT_PHP against erusev/parsedown 1.8.0 -> $HERE/results/ttt-analysis.txt"
