#!/usr/bin/env bash
#
# run-all-ttt-mvn.sh — run the TTT analysis for every mvn (Java/Maven) experiment under
# experiments/<format>/mvn/<lib>/, skipping any already analysed.
#
# Each such folder ships a run-ttt.sh that builds/install the analyzer, resolves the target library's
# jars, and writes results/ttt-analysis.txt (+ results/findings.json). Requires a JDK + Maven with
# Maven Central access. If mvn/java are not on PATH the script skips gracefully (exit 0) so the
# run-all-ttt.sh dispatcher can continue with the other ecosystems.
# The analyser project is ttt/mvn/pom.xml; each experiment's launcher builds/runs it from ttt/mvn/.
#
# Usage:  ./run-all-ttt-mvn.sh [filter-substring] [--force]     (FORCE=1 also works)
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

if ! command -v mvn >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "run-all-ttt-mvn.sh: SKIPPED — mvn/java not on PATH (needs a JDK + Maven with Maven Central)."
    exit 0
fi

TTTS=()
while IFS= read -r line; do TTTS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/mvn/*' -name run-ttt.sh | sort)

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
    echo "TTT (mvn): $rel"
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
echo "SUMMARY mvn ($total experiments; analysed=$ok failed=$failed skipped=$skipped)"
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
[ "$failed" -eq 0 ]
