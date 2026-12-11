#!/usr/bin/env bash
# PyCG-based TTT analysis on the stdlib `re` package (the recursive-descent pattern compiler).
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ANALYZER="$(cd "$HERE/../../../../ttt/pypi" && pwd)/ttt_pycg.py"
VENV="$HERE/.venv"
[ -x "$VENV/bin/python" ] || python3 -m venv "$VENV"
"$VENV/bin/python" -m pip -q install "pycg==0.0.7" >/dev/null 2>&1 || true
mkdir -p "$HERE/results"
SRC="$("$VENV/bin/python" -c 'import re,os;print(os.path.dirname(re.__file__))')/re"
[ -d "$SRC" ] || SRC="$("$VENV/bin/python" -c 'import re,os;print(os.path.dirname(re.__file__))')"
"$VENV/bin/python" "$ANALYZER" --package "$SRC" --infer-topology --entry-func compile --entry-func parse \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
