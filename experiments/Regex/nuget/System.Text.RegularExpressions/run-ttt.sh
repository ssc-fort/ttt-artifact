#!/usr/bin/env bash
# Run the Cecil/IL .NET TTT analysis (ttt/nuget/Ttt.Analysis) on the runtime built-in
# "System.Text.RegularExpressions", writing this directory's results/ttt-analysis.txt (+ findings.json).
# Mirrors the mvn/pypi/npm/go run-ttt.sh convention. Needs the .NET SDK.
#
# Regex loader. Ships in the .NET runtime (dotnet/runtime shared framework); not a standalone package.
# The pattern compiler (RegexParser) turns the pattern text into a node tree; nested groups `(((...)))`
# drive its group-parsing. Analysed straight off the shared-framework assembly rather than a published
# package, because the type lives in the runtime, not a NuGet download.
#
# The analyser has no dependency on its target: it reads the shared-framework IL directly.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"          # repo root (contains ttt/nuget/)
ANALYZER_PROJ="$ROOT/ttt/nuget/Ttt.Analysis/Ttt.Analysis.csproj"

ASM="System.Text.RegularExpressions"

command -v dotnet >/dev/null 2>&1 || { echo "run-ttt.sh: dotnet not on PATH" >&2; exit 1; }

mkdir -p "$HERE/results"

# Locate the newest installed Microsoft.NETCore.App shared framework that has the assembly.
DOTNET_ROOT="$(cd "$(dirname "$(command -v dotnet)")" && pwd)"
FW_DIR="$(ls -d "$DOTNET_ROOT"/shared/Microsoft.NETCore.App/*/ 2>/dev/null | sort -V | tail -1)"
[ -n "$FW_DIR" ] && [ -f "$FW_DIR/$ASM.dll" ] || { echo "run-ttt.sh: cannot find $ASM.dll in a shared framework under $DOTNET_ROOT" >&2; exit 1; }
FW_VERSION="$(basename "$FW_DIR")"

dotnet build "$ANALYZER_PROJ" -c Release --nologo -v quiet >/dev/null
ANALYZER_DLL="$(find "$ROOT/ttt/nuget/Ttt.Analysis/bin/Release" -name 'ttt-dotnet.dll' -print -quit)"

dotnet "$ANALYZER_DLL" \
    --package "$FW_DIR" --assembly "$ASM" \
    --entry-func Match --entry-func Matches --entry-func IsMatch --entry-func Replace \
    --target "$ASM@runtime-$FW_VERSION" \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
