#!/usr/bin/env bash
#
# run-all-ttt-nuget.sh — run every experiments/<format>/nuget/<pkg>/run-ttt.sh, i.e. the Cecil/IL
# .NET TTT analysis (ttt/nuget/Ttt.Analysis) for each NuGet package, writing each package's
# results/ttt-analysis.txt + results/findings.json in place. Needs Python 3 and the .NET 10 SDK/runtime; skips gracefully
# (exit 0) if dotnet is absent. Each per-package run-ttt.sh exits non-zero when it finds a triggered
# traversal — that is a RESULT, not a failure — so this orchestrator does not abort on it; it reports
# per package from the emitted findings.json instead.
#
# Usage:  ./run-all-ttt-nuget.sh [filter-substring]
#         TTT_TIMEOUT_SECONDS=120 ./run-all-ttt-nuget.sh YamlDotNet
# Each package (restore, build and analysis together) has a 60-second deadline by default.
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER="${1:-}"
TIMEOUT_SECONDS="${TTT_TIMEOUT_SECONDS:-60}"
if ! [[ "$TIMEOUT_SECONDS" =~ ^[1-9][0-9]*$ ]]; then
    echo "error: TTT_TIMEOUT_SECONDS must be a positive integer (seconds)." >&2
    exit 1
fi

if ! command -v dotnet >/dev/null 2>&1; then
    echo "run-all-ttt-nuget.sh: SKIPPED — dotnet not on PATH."
    exit 0
fi

command -v python3 >/dev/null 2>&1 || { echo "error: python3 is required for deadlines and findings summaries." >&2; exit 1; }
DEADLINE="$HERE/ttt/nuget/run-with-timeout.py"

echo "Checking prerequisites (.NET SDK >= 10, .NET 10 runtime, Python 3; ${TIMEOUT_SECONDS}s deadline)..."
SDK_VERSION="$(python3 "$DEADLINE" "$TIMEOUT_SECONDS" dotnet --version)" || {
    echo "error: cannot query the active .NET SDK; install the .NET 10 SDK and check dotnet --info." >&2; exit 1;
}
if ! [[ "$SDK_VERSION" =~ ^[0-9]+\. ]] || [ "${SDK_VERSION%%.*}" -lt 10 ]; then
    echo "error: active SDK is $SDK_VERSION; these net10.0 projects require SDK 10 or newer." >&2
    exit 1
fi
RUNTIMES="$(python3 "$DEADLINE" "$TIMEOUT_SECONDS" dotnet --list-runtimes)" || {
    echo "error: cannot list .NET runtimes." >&2; exit 1;
}
if ! [[ "$RUNTIMES" =~ Microsoft.NETCore.App[[:space:]]10\.0\. ]]; then
    echo "error: Microsoft.NETCore.App 10.0.x is required to run the analyser; install the .NET 10 SDK/runtime." >&2
    exit 1
fi
echo "Prerequisites OK (SDK $SDK_VERSION). NuGet access is required for packages absent from the local cache."

total=0; ok=0; failed=0
declare -a SUMMARY=()

MARKER="$(mktemp "${TMPDIR:-/tmp}/ttt-nuget.XXXXXX")" || exit 1
trap 'rm -f "$MARKER"' EXIT

# Do not descend into unrelated ecosystems' node_modules, virtualenvs or build trees.
for s in "$EXPERIMENTS"/*/nuget/*/run-ttt.sh; do
    [ -f "$s" ] || continue
    dir="$(dirname "$s")"; rel="${dir#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "TTT (nuget): $rel"; echo "----------------------------------------------------------------------"
    echo "Deadline: ${TIMEOUT_SECONDS}s for restore + build + analysis."
    touch "$MARKER"
    python3 "$DEADLINE" "$TIMEOUT_SECONDS" bash "$s"
    rc=$?                                              # exit 1 can mean "triggers found"
    if [ "$rc" -eq 130 ] || [ "$rc" -eq 143 ]; then exit "$rc"; fi
    if [ "$rc" -eq 124 ]; then
        failed=$((failed + 1)); SUMMARY+=("TIMEOUT $rel   (${TIMEOUT_SECONDS}s limit)")
        echo "result: TIMEOUT (${TIMEOUT_SECONDS}s limit)"
    elif [ "$rc" -gt 1 ]; then
        failed=$((failed + 1)); SUMMARY+=("FAILED  $rel   (exit $rc)")
        echo "result: FAILED (exit $rc; see diagnostics above)"
    elif [ -f "$dir/results/findings.json" ] && [ "$dir/results/findings.json" -nt "$MARKER" ]; then
        if line="$(python3 -c "
import json,sys
f=json.load(open(sys.argv[1]))
n=lambda a: len(a) if isinstance(a,list) else 0
print('topology=%d traversals=%d triggered=%d' % (n(f.get('composites')), n(f.get('traversals')), n(f.get('triggeredTraversals'))))
" "$dir/results/findings.json")"; then
            ok=$((ok + 1)); SUMMARY+=("ok      $rel   ($line)")
            echo "result: analysed ($line)"
        else
            failed=$((failed + 1)); SUMMARY+=("FAILED  $rel   (findings.json unreadable)")
            echo "result: FAILED (findings.json unreadable)"
        fi
    else
        failed=$((failed + 1)); SUMMARY+=("FAILED  $rel   (no fresh findings.json produced)")
        echo "result: FAILED (no fresh findings.json produced; existing results do not count)"
    fi
done

echo
echo "======================================================================"
if [ "$total" -eq 0 ]; then
    echo "SUMMARY nuget TTT (0 packages matching filter '$FILTER')"
else
    echo "SUMMARY nuget TTT ($total packages; ok=$ok failed=$failed)"
fi
echo "----------------------------------------------------------------------"
if [ "$total" -gt 0 ]; then
    for line in "${SUMMARY[@]}"; do echo "  $line"; done
fi
echo "======================================================================"
[ "$failed" -eq 0 ]
