#!/usr/bin/env bash
#
# run-all-povs-npm.sh — run the standalone PoV of every npm (Jelly-TTT-informed
# JavaScript) experiment instance (experiments/<format>/npm/<pkg>/instances/<id>/pov/main.js),
# writing one markdown report per PoV to outputs/npm/<package>--<instance>.md. Classifies as
#   stackoverflow  (RangeError "Maximum call stack size exceeded")
#   out-of-memory  ("JavaScript heap out of memory")
#   other error (<Type>) | timeout | other
# Needs node. Skips gracefully (exit 0) if node is absent. Each PoV's main.js loads the shared harness
# ttt/npm/pov-runner.js (a worker-thread watchdog) located by walking up the tree.
#
# Usage:  ./run-all-povs-npm.sh [filter-substring] [--force]     (FORCE=1 also works)
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT="$HERE/outputs/npm"
CAP_LINES=6000

if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER=""; FORCE="${FORCE:-}"
for arg in "$@"; do case "$arg" in --force|-f) FORCE=1 ;; *) [ -z "$FILTER" ] && FILTER="$arg" ;; esac; done

if ! command -v node >/dev/null 2>&1; then
    echo "run-all-povs-npm.sh: SKIPPED — node not on PATH."
    exit 0
fi
mkdir -p "$OUT"

total=0; skipped=0; crashed=0; timedout=0; other=0; othererr=0
declare -a SUMMARY=()

run_node_pov() {
    local pov="$1" rel="$2"
    local lib instance md ts result run_out run_rc escalation event errtype
    lib="$(sed -E 's#[^/]+/npm/([^/]+)/.*#\1#' <<<"$rel")"
    instance="$(basename "$(dirname "$pov")")"
    md="$OUT/${lib}--${instance}.md"
    ts="$(date '+%Y-%m-%dT%H:%M:%S%z')"

    if [ -f "$md" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (cached; --force to re-run)"; skipped=$((skipped+1)); SUMMARY+=("skipped       $rel"); return; fi

    # ensure the target package is installed (walk up to the package.json dir)
    local pkgdir="$pov"
    while [ ! -f "$pkgdir/package.json" ] && [ "$pkgdir" != "/" ]; do pkgdir="$(dirname "$pkgdir")"; done
    if [ -f "$pkgdir/package.json" ] && [ ! -d "$pkgdir/node_modules" ]; then
        (cd "$pkgdir" && npm install --no-audit --no-fund >/dev/null 2>&1) || true
    fi

    # Pin the V8 heap so out-of-memory verdicts are reproducible (default 8192 MB; override with
    # TTT_NODE_MB). ttt/npm/pov-runner.js applies the same value to the worker via resourceLimits, which
    # is the definitive cap since the escalating consume() runs there.
    run_out="$(cd "$pov" && NODE_OPTIONS="--max-old-space-size=${TTT_NODE_MB:-8192}" node main.js 2>&1 | tail -n "$CAP_LINES")"; run_rc=${PIPESTATUS[0]}
    if   grep -q "Maximum call stack size exceeded" <<<"$run_out"; then result="stackoverflow"; crashed=$((crashed+1));   SUMMARY+=("stackoverflow $rel")
    elif grep -q "JavaScript heap out of memory" <<<"$run_out";    then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel")
    elif grep -q "^other error:" <<<"$run_out";                    then errtype="$(printf '%s\n' "$run_out" | grep -m1 '^other error:' | sed -E 's/^other error: ([^ ]+).*/\1/')"; result="other error ($errtype)"; othererr=$((othererr+1)); SUMMARY+=("other-error   $rel ($errtype)")
    elif grep -q "timeout reached" <<<"$run_out";                  then result="timeout";       timedout=$((timedout+1)); SUMMARY+=("timeout       $rel")
    else                                                                result="other (rc=$run_rc)"; other=$((other+1)); SUMMARY+=("other         $rel")
    fi
    escalation="$(printf '%s\n' "$run_out" | grep '^input at level' | tail -n 12)"
    # LAST marker-wrapped exception block (the worker relays its first exception to the watchdog, which
    # re-emits it at the deadline -> survives the tail cap) + the classifier/review line.
    excblock="$(printf '%s\n' "$run_out" | awk '
        /--- other exception stacktrace started here ---/ {cur=$0 ORS; g=1; next}
        g {cur=cur $0 ORS}
        /--- other exception stacktrace ends here ---/ {last=cur; g=0}
        END {printf "%s", last}')"
    endline="$(printf '%s\n' "$run_out" | grep -m1 -E '^(other error:|note:)')"
    case "$result" in
        timeout)        crash="$(printf '%s\n' "$run_out" | grep -m1 'timeout reached')" ;;
        stackoverflow)  crash="$(printf '%s\n' "$run_out" | grep -A3 -m1 'Maximum call stack size exceeded' | head -n 4)" ;;
        out-of-memory)  crash="$(printf '%s\n' "$run_out" | grep -A3 -m1 'JavaScript heap out of memory' | head -n 4)" ;;
        *)              crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
    esac
    { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: node"; echo; echo "## trace"; echo; echo '```'
      [ -n "$escalation" ] && { printf '%s\n' "$escalation"; echo "..."; }
      [ -n "$crash" ]      && printf '%s\n' "$crash"
      [ -n "$excblock" ]   && printf '%s\n' "$excblock"
      [ -n "$endline" ]    && printf '%s\n' "$endline"
      echo '```'; } > "$md"
    echo "result: $result   (report: $md)"
}

POVS=()
while IFS= read -r line; do POVS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/npm/*/instances/*/pov/main.js' | sort)

for f in "${POVS[@]}"; do
    pov="$(dirname "$f")"; rel="${pov#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "PoV (npm): $rel"; echo "----------------------------------------------------------------------"
    run_node_pov "$pov" "$rel"
done

echo
echo "======================================================================"
if [ "$total" -eq 0 ]; then
    echo "SUMMARY npm (0 PoVs — no experiments/<format>/npm/<pkg>/instances/*/pov/main.js yet)"
else
    echo "SUMMARY npm ($total PoVs; timeout=$timedout crash=$crashed other-error=$othererr other=$other skipped=$skipped)"
    echo "reports in: $OUT"
fi
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
