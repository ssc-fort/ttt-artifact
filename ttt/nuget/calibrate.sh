#!/usr/bin/env bash
#
# calibrate.sh — known-answer calibration of ttt/nuget/Ttt.Analysis against ttt/nuget/Ttt.Fixtures, the
# .NET analogue of `go test ./...` over ttt/go/fixtures and of src/test/.../TTTAnalysisTest.java.
#
# Two positive controls (a direct composite and an indirect one through a holder type) must be
# reported as triggered traversals; the negative control — the identical recursive shape over a
# non-composite — must not be reported at all.
#
# Usage:  ./calibrate.sh          # exit 0 = all checks pass
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

command -v dotnet >/dev/null 2>&1 || { echo "calibrate.sh: SKIPPED — dotnet not on PATH."; exit 0; }

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
REPORT="$WORK/report.txt"

echo "building fixtures ..."
dotnet publish "$HERE/Ttt.Fixtures/Ttt.Fixtures.csproj" -c Release -o "$WORK/fixtures" \
    --nologo -v quiet >/dev/null || { echo "calibrate.sh: fixtures build FAILED"; exit 1; }

echo "running the analyser ..."
dotnet build "$HERE/Ttt.Analysis/Ttt.Analysis.csproj" -c Release --nologo -v quiet >/dev/null \
    || { echo "calibrate.sh: analyser build FAILED"; exit 1; }
ANALYZER_DLL="$(find "$HERE/Ttt.Analysis/bin/Release" -name 'ttt-dotnet.dll' -print -quit)"
dotnet "$ANALYZER_DLL" \
    --package "$WORK/fixtures" --assembly Ttt.Fixtures --entry-func Parse --target fixtures \
    > "$REPORT" 2>"$WORK/stderr.txt"
rc=$?
if [ "$rc" -gt 1 ]; then                      # 0 = no triggers, 1 = triggers found; >1 = broken
    echo "calibrate.sh: analyser exited $rc"; cat "$WORK/stderr.txt"; exit 1
fi
cat "$REPORT"

fail=0
check() {   # check <description> <grep-args...>
    local desc="$1"; shift
    if grep -q "$@" "$REPORT"; then echo "  ok    $desc"; else echo "  FAIL  $desc"; fail=$((fail+1)); fi
}
check_absent() {
    local desc="$1"; shift
    if grep -q "$@" "$REPORT"; then echo "  FAIL  $desc"; fail=$((fail+1)); else echo "  ok    $desc"; fi
}

echo
echo "checks:"
# Topology — the direct composite and the one-hop indirect composite.
check        "composite TreeNode -> TreeNode [COLLECTION]" -E 'Ttt\.Fixtures\.TreeNode -> Ttt\.Fixtures\.TreeNode \[COLLECTION\]'
check        "composite MapNode -> MapNode [INDIRECT] via NodeTuple" -E 'Ttt\.Fixtures\.MapNode -> Ttt\.Fixtures\.MapNode \[INDIRECT\].*NodeTuple'
# Traversal — both recursive descents, with the heap flow confirmed.
check        "traversal TreeWalker.Walk (confirmed)" -E 'TreeWalker: .*Walk.*\[confirmed\]'
check        "traversal MapVisitor.Visit (confirmed)" -E 'MapVisitor: .*Visit.*\[confirmed\]'
# Trigger — both reachable from a public Parse.
check        "trigger TreeWalker.Walk <- Parse" -E 'TreeWalker: .*Walk.*<- entry .*Parse'
check        "trigger MapVisitor.Visit <- Parse" -E 'MapVisitor: .*Visit.*<- entry .*Parse'
# Negative control — recursion without a composite is not a traversal.
check_absent "DepthCounter.Count is NOT a traversal" -E 'DepthCounter: .*Count'

echo
if [ "$fail" -eq 0 ]; then echo "calibration PASSED (7/7)"; exit 0; fi
echo "calibration FAILED ($fail check(s))"; exit 1
