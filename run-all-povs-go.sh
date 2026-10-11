#!/usr/bin/env bash
#
# run-all-povs-go.sh — build and run the standalone PoV of every go experiment instance
# (experiments/<format>/go/<pkg>/instances/<id>/pov/main.go), writing one markdown report per PoV to
# outputs/go/<library>--<instance>.md. Classifies each run as
#   stackoverflow | out-of-memory | other error (<Type>) | timeout | other | build-fail
# Needs the Go toolchain. Skips gracefully (exit 0) if go is absent.
#
# Each PoV is invoked with -escalate: that is the mode that generates g(n) in process and prints the
# shared per-level trace ("input at level N is B bytes, generated in Xms and consumed in Yms"), which
# build-analysis-summary.py reads to separate a plain timeout from a time-blowout.
#
# Memory: Go has no equivalent of -Xmx / --max-old-space-size (GOMEMLIMIT is a GC target, not a hard
# cap), so the bound is the PoV's own -cap watchdog, which aborts when the live heap passes the cap
# rather than letting the machine die. A watchdog abort is classified out-of-memory — every
# accumulated point is reachable, so crossing the cap is terminal — and the report's **runner** line
# records the cap so the inference is visible. Default 4 GB; override with TTT_GO_CAP_GB.
#
# Usage:  ./run-all-povs-go.sh [filter-substring] [--force]     (FORCE=1 also works)
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_GO="$HERE/outputs/go"
CAP_LINES=6000
CAP_GB="${TTT_GO_CAP_GB:-4}"

if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER=""; FORCE="${FORCE:-}"
for arg in "$@"; do case "$arg" in --force|-f) FORCE=1 ;; --no-venv) ;; *) [ -z "$FILTER" ] && FILTER="$arg" ;; esac; done

if ! command -v go >/dev/null 2>&1; then
    echo "run-all-povs-go.sh: SKIPPED — go not on PATH."
    exit 0
fi
mkdir -p "$OUT_GO"

total=0; skipped=0; crashed=0; timedout=0; other=0; othererr=0; buildfail=0
declare -a SUMMARY=()

run_go_pov() {
    local pov="$1" rel="$2"
    local lib instance md ts result run_out build_out build_rc run_rc bin escalation excblock endline crash errtype
    # <format>/go/<lib>/instances/<id>/pov  — one library per package directory
    lib="$(sed -E 's#[^/]+/go/([^/]+)/.*#\1#' <<<"$rel")"
    instance="$(basename "$(dirname "$pov")")"
    md="$OUT_GO/${lib}--${instance}.md"
    ts="$(date '+%Y-%m-%dT%H:%M:%S%z')"

    if [ -f "$md" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (cached; --force to re-run)"; skipped=$((skipped+1)); SUMMARY+=("skipped       $rel"); return; fi

    bin="$pov/.ttt-pov-bin"
    build_out="$(cd "$pov" && go build -o "$bin" . 2>&1)"; build_rc=$?
    if [ "$build_rc" -ne 0 ]; then
        result="build-fail"; run_out="$build_out"; buildfail=$((buildfail+1)); SUMMARY+=("build-fail    $rel")
    else
        run_out="$(cd "$pov" && "$bin" -escalate -cap "$CAP_GB" 2>&1 | tail -n "$CAP_LINES")"; run_rc=${PIPESTATUS[0]}
        rm -f "$bin"
        # Order matters: a fatal runtime error is the strongest signal, then the watchdog's pre-emptive
        # abort, then the harness's own end-state lines. Never classify on the exit code — a fatal Go
        # error exits 2 from a compiled binary but 1 through `go run`.
        if   grep -q "fatal error: stack overflow" <<<"$run_out";  then result="stackoverflow"; crashed=$((crashed+1));   SUMMARY+=("stackoverflow $rel")
        elif grep -q "out of memory" <<<"$run_out";                then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel")
        elif grep -q "^watchdog: live heap passed" <<<"$run_out";  then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel (watchdog)")
        elif grep -q "^other error:" <<<"$run_out";                then errtype="$(printf '%s\n' "$run_out" | grep -m1 '^other error:' | sed -E 's/^other error: ([^ ]+).*/\1/')"; result="other error ($errtype)"; othererr=$((othererr+1)); SUMMARY+=("other-error   $rel ($errtype)")
        elif grep -q "timeout reached" <<<"$run_out";              then result="timeout";       timedout=$((timedout+1)); SUMMARY+=("timeout       $rel")
        else                                                            result="other (rc=$run_rc)"; other=$((other+1)); SUMMARY+=("other         $rel")
        fi
    fi
    escalation="$(printf '%s\n' "$run_out" | grep '^input at level' | tail -n 12)"
    # The LAST marker-wrapped exception block: the harness re-emits the first caught error (bounded)
    # at the very end, so this survives the tail cap even for deep-recursion traces.
    excblock="$(printf '%s\n' "$run_out" | awk '
        /--- other exception stacktrace started here ---/ {cur=$0 ORS; g=1; next}
        g {cur=cur $0 ORS}
        /--- other exception stacktrace ends here ---/ {last=cur; g=0}
        END {printf "%s", last}')"
    # the classifier / review line the end-state prints ("other error:" drives other-error; "note:"
    # flags an error that ended escalation after earlier successes without changing the verdict; the
    # consumer-rejection line records the level at which the library stopped accepting the inputs).
    endline="$(printf '%s\n' "$run_out" | grep -m1 -E '^(other error:|note:|consumer rejected)')"
    case "$result" in
        timeout)        crash="$(printf '%s\n' "$run_out" | grep -m1 'timeout reached'; printf '%s\n' "$run_out" | grep -m1 '^reached level')" ;;
        stackoverflow)  crash="$(printf '%s\n' "$run_out" | awk '/goroutine stack exceeds|fatal error: stack overflow/{f=1} f{print;n++} f&&n>=26{print "\t... (stack frames truncated)"; exit}')" ;;
        out-of-memory)  crash="$(printf '%s\n' "$run_out" | awk '/out of memory|^watchdog: live heap passed/{f=1} f{print;n++} f&&n>=41{print "\t... (truncated)"; exit}')" ;;
        build-fail)     crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
        *)              crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
    esac
    { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: go (\`-escalate -cap $CAP_GB\`; a watchdog abort at the cap is reported out-of-memory)"; echo; echo "## trace"; echo; echo '```'
      [ -n "$escalation" ] && { printf '%s\n' "$escalation"; echo "..."; }
      [ -n "$crash" ]      && printf '%s\n' "$crash"
      [ -n "$excblock" ]   && printf '%s\n' "$excblock"
      [ -n "$endline" ]    && printf '%s\n' "$endline"
      echo '```'; } > "$md"
    echo "result: $result   (report: $md)"
}

POVS=()
while IFS= read -r line; do POVS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/go/*/instances/*/pov/main.go' | sort)

for f in "${POVS[@]}"; do
    pov="$(dirname "$f")"; rel="${pov#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "PoV (go): $rel"; echo "----------------------------------------------------------------------"
    run_go_pov "$pov" "$rel"
done

echo
echo "======================================================================"
if [ "$total" -eq 0 ]; then
    echo "SUMMARY go (0 PoVs — no experiments/<format>/go/<pkg>/instances/*/pov/main.go yet)"
else
    echo "SUMMARY go ($total PoVs; timeout=$timedout crash=$crashed other-error=$othererr other=$other build-fail=$buildfail skipped=$skipped)"
    echo "reports in: $OUT_GO"
fi
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
