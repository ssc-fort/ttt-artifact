#!/usr/bin/env bash
# Run the PyCG-based TTT analysis (annotation-free inference) on the installed pypdf source,
# writing results/ttt-analysis.txt (+ findings.json). Mirrors the mvn run-ttt.sh convention.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ANALYZER="$(cd "$HERE/../../../../ttt/pypi" && pwd)/ttt_pycg.py"
VENV="$HERE/.venv"
[ -x "$VENV/bin/python" ] || python3 -m venv "$VENV"
"$VENV/bin/python" -m pip -q install "pycg==0.0.7" >/dev/null 2>&1 || true
[ -s "$HERE/requirements.txt" ] && "$VENV/bin/python" -m pip -q install -r "$HERE/requirements.txt" >/dev/null 2>&1 || true
mkdir -p "$HERE/results"
SRC="$("$VENV/bin/python" -c 'import pypdf,os;print(os.path.dirname(pypdf.__file__))')"
"$VENV/bin/python" "$ANALYZER" --package "$SRC" --infer-topology --entry-func read_object --entry-func read_from_stream \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
