#!/usr/bin/env bash
# PyCG-based TTT analysis on openpyxl. PoVs are added after the container-format (zip-bomb/entity) harness.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ANALYZER="$(cd "$HERE/../../../../ttt/pypi" && pwd)/ttt_pycg.py"
VENV="$HERE/.venv"
[ -x "$VENV/bin/python" ] || python3 -m venv "$VENV"
"$VENV/bin/python" -m pip -q install "pycg==0.0.7" >/dev/null 2>&1 || true
[ -s "$HERE/requirements.txt" ] && "$VENV/bin/python" -m pip -q install -r "$HERE/requirements.txt" >/dev/null 2>&1 || true
mkdir -p "$HERE/results"
SRC="$("$VENV/bin/python" -c 'import openpyxl,os;print(os.path.dirname(openpyxl.__file__))')"
"$VENV/bin/python" "$ANALYZER" --package "$SRC" --infer-topology --entry-func load_workbook \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
