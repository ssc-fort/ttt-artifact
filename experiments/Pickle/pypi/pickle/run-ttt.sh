#!/usr/bin/env bash
# Run the PyCG-based TTT analysis (annotation-free inference) on the installed pickle source,
# writing results/ttt-analysis.txt (+ findings.json). Mirrors the mvn run-ttt.sh convention.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ANALYZER="$(cd "$HERE/../../../../ttt/pypi" && pwd)/ttt_pycg.py"
VENV="$HERE/.venv"
[ -x "$VENV/bin/python" ] || python3 -m venv "$VENV"
"$VENV/bin/python" -m pip -q install "pycg==0.0.7" >/dev/null 2>&1 || true
[ -s "$HERE/requirements.txt" ] && "$VENV/bin/python" -m pip -q install -r "$HERE/requirements.txt" >/dev/null 2>&1 || true
mkdir -p "$HERE/results"
mkdir -p "$HERE/_src/pickle"
H="$HERE" "$VENV/bin/python" -c 'import pickle,shutil,os;shutil.copy(pickle.__file__, os.path.join(os.environ["H"],"_src","pickle","pickle.py"))'
SRC="$HERE/_src/pickle"   # dir basename "pickle" so the report target reads "pickle"
"$VENV/bin/python" "$ANALYZER" --package "$SRC" --infer-topology --entry-func load --entry-func load_reduce \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
