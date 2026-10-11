#!/usr/bin/env bash
#
# run-all-ttt.sh — run the TTT analysis for EVERY experiment, by dispatching to the per-ecosystem
# drivers. Each driver finds the run-ttt.sh scripts for its package type, runs the ones not already
# analysed (results/ttt-analysis.txt missing), and requires only that ecosystem's toolchain:
#
#   run-all-ttt-mvn.sh    experiments/<format>/mvn/<lib>/    (JDK + Maven; Java analyzer)
#   run-all-ttt-pypi.sh   experiments/<format>/pypi/<pkg>/   (python3; PyCG analyzer)
#   run-all-ttt-npm.sh    experiments/<format>/npm/<pkg>/    (node + npm; JS analyzer ttt_js.js)
#   run-all-ttt-go.sh     experiments/<format>/go/<pkg>/     (Go toolchain; Go analyser go-ttt)
#
# A driver whose toolchain is absent skips itself (exit 0), so the others still run.
# Arguments (an optional path-substring filter and/or --force) are passed through to each driver.
#
# Usage:
#   ./run-all-ttt.sh                 # analyse everything not yet done, across all ecosystems
#   ./run-all-ttt.sh saxon           # only experiments whose path matches the filter
#   ./run-all-ttt.sh --force         # re-analyse everything
#   FORCE=1 ./run-all-ttt.sh
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

rc=0
for sub in run-all-ttt-mvn.sh run-all-ttt-pypi.sh run-all-ttt-npm.sh run-all-ttt-go.sh; do
    echo
    echo "######################################################################"
    echo "## $sub"
    echo "######################################################################"
    FORCE="${FORCE:-}" bash "$HERE/$sub" "$@" || rc=$?
done

echo
echo "run-all-ttt.sh: done (dispatched to mvn + pypi + npm + go; overall rc=$rc)"
exit "$rc"
