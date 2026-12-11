#!/usr/bin/env bash
#
# run-all-ttt-pypi.sh — run the TTT analysis for every pypi (Python) experiment under
# experiments/<format>/pypi/<pkg>/, skipping any already analysed.
#
# Each such folder ships a run-ttt.sh that creates a venv, installs the target package + PyCG, runs
# the PyCG-based analyzer (ttt/pypi/ttt_pycg.py, --infer-topology) and writes
# results/ttt-analysis.txt (+ results/findings.json). Needs python3 (no JDK/Maven). If python3 is not
# on PATH the script skips gracefully (exit 0).
#
# Usage:  ./run-all-pypi.sh [filter-substring] [--force]     (FORCE=1 also works)
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [ -d "$HERE/experiments" ]; then
    EXPERIMENTS="$HERE/experiments"
else
    EXPERIMENTS="$HERE"
    while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do
        EXPERIMENTS="$(dirname "$EXPERIMENTS")"
    done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER="${1:-}"
FORCE="${FORCE:-}"
for arg in "$@"; do case "$arg" in --force|-f) FORCE=1 ;; esac; done
case "$FILTER" in --force|-f) FILTER="" ;; esac

if ! command -v python3 >/dev/null 2>&1; then
    echo "run-all-ttt-pypi.sh: SKIPPED — python3 not on PATH."
    exit 0
fi

TTTS=()
while IFS= read -r line; do TTTS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/pypi/*' -name run-ttt.sh | sort)

total=0; ran=0; skipped=0; ok=0; failed=0
declare -a SUMMARY=()

for ttt in "${TTTS[@]}"; do
    dir="$(dirname "$ttt")"
    rel="${dir#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    marker="$dir/results/ttt-analysis.txt"

    echo
    echo "======================================================================"
    echo "TTT (pypi): $rel"
    echo "----------------------------------------------------------------------"

    if [ -f "$marker" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (results/ttt-analysis.txt exists; use --force to re-run)"
        skipped=$((skipped + 1)); SUMMARY+=("skipped   $rel")
        continue
    fi

    if bash "$ttt"; then
        ran=$((ran + 1)); ok=$((ok + 1)); SUMMARY+=("ok        $rel")
        echo "result: analysed -> $marker"
    else
        rc=$?
        ran=$((ran + 1)); failed=$((failed + 1)); SUMMARY+=("FAILED(rc=$rc) $rel")
        echo "result: FAILED (rc=$rc)"
    fi
done

echo
echo "======================================================================"
echo "SUMMARY pypi ($total experiments; analysed=$ok failed=$failed skipped=$skipped)"
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
[ "$failed" -eq 0 ]
