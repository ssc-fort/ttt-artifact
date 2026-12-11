#!/usr/bin/env bash
#
# run-all-ttt-npm.sh — run every experiments/<format>/npm/<pkg>/run-ttt.sh, i.e. the Jelly-backed
# JS TTT analysis (ttt/npm/ttt_js.js) for each npm package, writing each package's
# results/ttt-analysis.txt + results/findings.json in place. Needs node + npm; skips gracefully (exit 0) if node is
# absent. Each per-package run-ttt.sh exits non-zero when it finds a triggered traversal — that is a
# RESULT, not a failure — so this orchestrator does not abort on it; it reports per package from the
# emitted findings.json instead.
#
# Usage:  ./run-all-ttt-npm.sh [filter-substring]
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER="${1:-}"

if ! command -v node >/dev/null 2>&1; then
    echo "run-all-ttt-npm.sh: SKIPPED — node not on PATH."
    exit 0
fi

total=0; ok=0; failed=0
declare -a SUMMARY=()

SCRIPTS=()
while IFS= read -r line; do SCRIPTS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/npm/*/run-ttt.sh' | sort)

for s in "${SCRIPTS[@]}"; do
    dir="$(dirname "$s")"; rel="${dir#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "TTT (npm): $rel"; echo "----------------------------------------------------------------------"
    bash "$s" || true                                   # exit 1 = "triggers found", not a failure
    if [ -f "$dir/results/findings.json" ]; then
        line="$(node -e "const f=require('$dir/results/findings.json');const n=(a)=>Array.isArray(a)?a.length:0;process.stdout.write('topology='+n(f.composites)+' traversals='+n(f.traversals)+' triggered='+n(f.triggeredTraversals))" 2>/dev/null || echo 'findings.json unreadable')"
        ok=$((ok + 1)); SUMMARY+=("ok      $rel   ($line)")
    else
        failed=$((failed + 1)); SUMMARY+=("FAILED  $rel   (no findings.json produced)")
    fi
done

echo
echo "======================================================================"
if [ "$total" -eq 0 ]; then
    echo "SUMMARY npm TTT (0 packages — no experiments/<format>/npm/<pkg>/run-ttt.sh yet)"
else
    echo "SUMMARY npm TTT ($total packages; ok=$ok failed=$failed)"
fi
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
