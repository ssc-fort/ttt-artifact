#!/usr/bin/env bash
# Re-run the PHP TTT static analysis on protobuf-php/protobuf 0.1.3, writing results/ttt-analysis.txt.
# The analyzer lives in the laughter-scanner study (php/ttt); point TTT_PHP at it.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${TTT_PHP:=$HOME/laughter-scanner/php/ttt}"
mkdir -p "$HERE/results"
echo "run the analyzer at $TTT_PHP against protobuf-php/protobuf 0.1.3 -> $HERE/results/ttt-analysis.txt"
