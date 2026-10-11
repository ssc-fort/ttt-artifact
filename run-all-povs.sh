#!/usr/bin/env bash
#
# run-all-povs.sh — build and run the standalone PoV of EVERY experiment instance, by dispatching to
# the per-ecosystem runners. Each runner discovers the PoVs for its package type, runs the ones whose
# report doesn't already exist (unless --force), classifies the outcome, and writes one markdown
# report per PoV:
#
#   run-all-povs-mvn.sh    experiments/<format>/mvn/<pkg>/instances/<id>/pov/pom.xml   -> outputs/mvn/
#   run-all-povs-pypi.sh   experiments/<format>/pypi/<pkg>/instances/<id>/pov/main.py  -> outputs/pypi/
#   run-all-povs-npm.sh    experiments/<format>/npm/<pkg>/instances/<id>/pov/main.js   -> outputs/npm/
#   run-all-povs-go.sh     experiments/<format>/go/<pkg>/instances/<id>/pov/main.go    -> outputs/go/
#
# A runner whose toolchain is absent skips itself (exit 0), so the others still run.
# Arguments (an optional path-substring filter, --force, --no-venv) are passed through to each runner
# (each ignores flags it doesn't use).
#
# Usage:
#   ./run-all-povs.sh                 # all PoVs across all ecosystems, skipping cached reports
#   ./run-all-povs.sh saxon           # only PoVs whose path matches the filter
#   ./run-all-povs.sh --force         # re-run even if a report exists
#   ./run-all-povs.sh --no-venv       # pypi: use current python3 (deps assumed installed)
#   FORCE=1 ./run-all-povs.sh
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

rc=0
for sub in run-all-povs-mvn.sh run-all-povs-pypi.sh run-all-povs-npm.sh run-all-povs-go.sh; do
    echo
    echo "######################################################################"
    echo "## $sub"
    echo "######################################################################"
    FORCE="${FORCE:-}" bash "$HERE/$sub" "$@" || rc=$?
done

echo
echo "run-all-povs.sh: done (dispatched to mvn + pypi + npm + go; overall rc=$rc)"
echo "reports in: $HERE/outputs/{mvn,pypi,npm,go}"
exit "$rc"
