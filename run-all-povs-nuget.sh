#!/usr/bin/env bash
#
# run-all-povs-nuget.sh — run the standalone PoV of every nuget (Cecil-TTT-informed .NET)
# experiment instance (experiments/<format>/nuget/<pkg>/instances/<id>/pov/pov.csproj), writing one
# markdown report per PoV to outputs/nuget/<package>--<instance>.md. Classifies as
#   stackoverflow  ("Stack overflow." — the runtime aborts, StackOverflowException is uncatchable)
#   out-of-memory  (OutOfMemoryException)
#   other error (<Type>) | timeout | other | build-fail
# Needs the .NET SDK. Skips gracefully (exit 0) if dotnet is absent. Each PoV's Program.cs calls the
# shared harness ttt/nuget/Ttt.PovRunner (a watchdog thread + the escalating generate/consume loop),
# reached through a ProjectReference so exercising a library never puts it on the analyser's
# dependency graph.
#
# Usage:  ./run-all-povs-nuget.sh [filter-substring] [--force]     (FORCE=1 also works)
# Build deadline: TTT_BUILD_TIMEOUT_SECONDS (default 60).
# PoV watchdog: TTT_TIMEOUT (default 60), with an external kill deadline five seconds later.
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT="$HERE/outputs/nuget"
CAP_LINES=6000

if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER=""; FORCE="${FORCE:-}"
for arg in "$@"; do case "$arg" in --force|-f) FORCE=1 ;; *) [ -z "$FILTER" ] && FILTER="$arg" ;; esac; done

if ! command -v dotnet >/dev/null 2>&1; then
    echo "run-all-povs-nuget.sh: SKIPPED — dotnet not on PATH."
    exit 0
fi
command -v python3 >/dev/null 2>&1 || { echo "error: python3 is required for external deadlines." >&2; exit 1; }
DEADLINE="$HERE/ttt/nuget/run-with-timeout.py"
BUILD_TIMEOUT="${TTT_BUILD_TIMEOUT_SECONDS:-60}"
POV_TIMEOUT="${TTT_TIMEOUT:-60}"
if ! [[ "$BUILD_TIMEOUT" =~ ^[1-9][0-9]*$ ]] || ! [[ "$POV_TIMEOUT" =~ ^[1-9][0-9]*$ ]]; then
    echo "error: TTT_BUILD_TIMEOUT_SECONDS and TTT_TIMEOUT must be positive integers (seconds)." >&2
    exit 1
fi
RUN_LIMIT=$((POV_TIMEOUT + 5))
mkdir -p "$OUT"
WORK="$(mktemp -d "${TMPDIR:-/tmp}/ttt-nuget-povs.XXXXXX")" || exit 1
trap 'rm -rf "$WORK"' EXIT

# Pin the GC heap so out-of-memory verdicts are reproducible across machines regardless of physical
# RAM (default 8192 MB; override with TTT_DOTNET_HEAP_MB). This is the .NET counterpart of node's
# --max-old-space-size: DOTNET_GCHeapHardLimit takes a hex byte count.
HEAP_MB="${TTT_DOTNET_HEAP_MB:-8192}"
HEAP_HEX="$(printf '0x%x' $((HEAP_MB * 1024 * 1024)))"

total=0; skipped=0; crashed=0; timedout=0; other=0; othererr=0; buildfail=0
declare -a SUMMARY=()

run_dotnet_pov() {
    local pov="$1" rel="$2"
    local lib instance md ts result run_out run_rc escalation excblock endline errtype crash dll build_out build_rc
    local -a build_status
    lib="$(printf '%s\n' "$rel" | sed -E 's#[^/]+/nuget/([^/]+)/.*#\1#')"
    instance="$(basename "$(dirname "$pov")")"
    md="$OUT/${lib}--${instance}.md"
    ts="$(date '+%Y-%m-%dT%H:%M:%S%z')"

    if [ -f "$md" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (cached; --force to re-run)"; skipped=$((skipped+1)); SUMMARY+=("skipped       $rel"); return; fi

    echo "Building PoV (restore + build deadline: ${BUILD_TIMEOUT}s)..."
    python3 "$DEADLINE" "$BUILD_TIMEOUT" dotnet build "$pov/pov.csproj" -c Release --nologo -v minimal 2>&1 | tee "$WORK/build.log"
    build_status=("${PIPESTATUS[@]}"); build_rc=${build_status[0]}
    if [ "$build_rc" -eq 130 ] || [ "$build_rc" -eq 143 ]; then exit "$build_rc"; fi
    if [ "${build_status[1]}" -ne 0 ]; then echo "error: could not capture build diagnostics." >&2; exit 1; fi
    build_out="$(tail -n 40 "$WORK/build.log")"
    dll=""
    if [ "$build_rc" -eq 0 ]; then
        dll="$(find "$pov/bin/Release" -name 'pov.dll' -print -quit 2>/dev/null)"
    fi
    if [ "$build_rc" -ne 0 ] || [ -z "$dll" ]; then
        result="build-fail"; buildfail=$((buildfail+1)); SUMMARY+=("build-fail    $rel")
        [ "$build_rc" -ne 124 ] || build_out="Build timed out after ${BUILD_TIMEOUT}s."$'\n'"$build_out"
        [ "$build_rc" -ne 0 ] || build_out="${build_out}"$'\n'"No pov.dll produced by the build."
        { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: dotnet (heap cap ${HEAP_MB} MB)"; echo; echo "## trace"; echo; echo '```'
          printf '%s\n' "$build_out" | tail -n 40
          echo '```'; } > "$md"
        echo "result: $result   (report: $md)"
        return
    fi

    echo "Running PoV (watchdog: ${POV_TIMEOUT}s; external deadline: ${RUN_LIMIT}s)..."
    run_out="$(cd "$pov" && DOTNET_GCHeapHardLimit="$HEAP_HEX" TTT_TIMEOUT="$POV_TIMEOUT" \
        python3 "$DEADLINE" "$RUN_LIMIT" dotnet "$dll" 2>&1 | tail -n "$CAP_LINES"
        exit "${PIPESTATUS[0]}")"; run_rc=$?
    if [ "$run_rc" -eq 130 ] || [ "$run_rc" -eq 143 ]; then exit "$run_rc"; fi
    echo "Writing Markdown report (PoV exit: $run_rc)..."
    # Most frequent managed frame line in the trace: a stack overflow unwinds the same recursive
    # method thousands of times, so a high count is the platform-independent fingerprint. (On Linux
    # .NET prints the "Stack overflow." banner; on macOS it aborts via signal with only a managed
    # trace, so the banner match below is necessary but not sufficient.)
    maxframe="$(printf '%s\n' "$run_out" | grep -E '^[[:space:]]+at ' | sort | uniq -c | sort -rn | awk 'NR==1{print $1+0}')"; maxframe="${maxframe:-0}"
    # Stream traces through pipes: large here-strings can stall in Homebrew Bash 5.3.
    # Let grep consume all input so pipefail does not mistake printf's SIGPIPE for no match.
    if   printf '%s\n' "$run_out" | grep "Stack overflow" >/dev/null;          then result="stackoverflow"; crashed=$((crashed+1));   SUMMARY+=("stackoverflow $rel")
    elif printf '%s\n' "$run_out" | grep "OutOfMemoryException" >/dev/null;    then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel")
    elif { [ "$run_rc" = 134 ] || [ "$run_rc" = 138 ] || [ "$run_rc" = 139 ]; } && [ "$maxframe" -ge 50 ]; then
                                                               result="stackoverflow (rc=$run_rc)"; crashed=$((crashed+1)); SUMMARY+=("stackoverflow $rel")
    elif printf '%s\n' "$run_out" | grep "^other error:" >/dev/null;           then errtype="$(printf '%s\n' "$run_out" | grep -m1 '^other error:' | sed -E 's/^other error: ([^ ]+).*/\1/')"; result="other error ($errtype)"; othererr=$((othererr+1)); SUMMARY+=("other-error   $rel ($errtype)")
    elif [ "$run_rc" -eq 124 ] || printf '%s\n' "$run_out" | grep "timeout reached" >/dev/null; then result="timeout"; timedout=$((timedout+1)); SUMMARY+=("timeout       $rel")
    else                                                       result="other (rc=$run_rc)"; other=$((other+1)); SUMMARY+=("other         $rel")
    fi

    escalation="$(printf '%s\n' "$run_out" | grep '^input at level' | tail -n 12)"
    # LAST marker-wrapped exception block (the watchdog re-emits the first exception at the deadline
    # -> survives the tail cap) + the classifier/review line.
    excblock="$(printf '%s\n' "$run_out" | awk '
        /--- other exception stacktrace started here ---/ {cur=$0 ORS; g=1; next}
        g {cur=cur $0 ORS}
        /--- other exception stacktrace ends here ---/ {last=cur; g=0}
        END {printf "%s", last}')"
    endline="$(printf '%s\n' "$run_out" | grep -m1 -E '^(other error:|note:)')"
    case "$result" in
        # The deadline report is three lines: "timeout reached", "reached level N" and, when the
        # consumer rejected the generated inputs, the line build-analysis-summary.py keys on. They
        # are not adjacent in the raw output — the escalating loop is still printing its own lines
        # while the watchdog writes — so each is picked out on its own rather than by -A context.
        timeout)        crash="$(printf '%s\n' "$run_out" | grep -E '^(timeout reached|reached level |consumer rejected generated inputs|TIMEOUT after)' | head -n 4)" ;;
        stackoverflow*) crash="$(printf '%s\n' "$run_out" | grep -A3 -m1 'Stack overflow' | head -n 4)"
                        [ -n "$crash" ] || crash="$(printf 'exit %s; most frequent managed frames:\n' "$run_rc"
                            printf '%s\n' "$run_out" | grep -E '^[[:space:]]+at ' | sort | uniq -c | sort -rn | head -n 4)" ;;
        out-of-memory)  crash="$(printf '%s\n' "$run_out" | grep -A3 -m1 'OutOfMemoryException' | head -n 4)" ;;
        *)              crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
    esac
    { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: dotnet (heap cap ${HEAP_MB} MB)"; echo; echo "## trace"; echo; echo '```'
      [ -n "$escalation" ] && { printf '%s\n' "$escalation"; echo "..."; }
      [ -n "$crash" ]      && printf '%s\n' "$crash"
      [ -n "$excblock" ]   && printf '%s\n' "$excblock"
      [ -n "$endline" ]    && printf '%s\n' "$endline"
      echo '```'; } > "$md"
    echo "result: $result   (report: $md)"
}

POVS=()
while IFS= read -r line; do POVS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/nuget/*/instances/*/pov/pov.csproj' | sort)

for f in "${POVS[@]}"; do
    pov="$(dirname "$f")"; rel="${pov#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "PoV (nuget): $rel"; echo "----------------------------------------------------------------------"
    run_dotnet_pov "$pov" "$rel"
done

echo
echo "======================================================================"
if [ "$total" -eq 0 ]; then
    echo "SUMMARY nuget (0 PoVs — no experiments/<format>/nuget/<pkg>/instances/*/pov/pov.csproj yet)"
else
    echo "SUMMARY nuget ($total PoVs; timeout=$timedout crash=$crashed other-error=$othererr build-fail=$buildfail other=$other skipped=$skipped)"
    echo "reports in: $OUT"
fi
echo "----------------------------------------------------------------------"
if [ "$total" -gt 0 ]; then
    for line in "${SUMMARY[@]}"; do echo "  $line"; done
fi
echo "======================================================================"
