#!/usr/bin/env bash
# Run the Cecil/IL .NET TTT analysis (ttt/nuget/Ttt.Analysis) on the NuGet package
# "SixLabors.Fonts", writing this directory's results/ttt-analysis.txt (+ findings.json).
# Mirrors the mvn/pypi/npm/go run-ttt.sh convention. Needs the .NET SDK.
#
# TTF/OpenType loader. Parses the sfnt table directory and the glyf table; composite glyphs reference
# other glyphs, so the composite-glyph loader walks a self-referential glyph graph.
#
# NOTE: SixLabors.Fonts 3.x is distributed under the Six Labors Split License and enforces a BUILD-TIME
# license check — a project that references the package will not compile without a license key, so the
# usual "pin as a PackageReference, publish, read the IL" path cannot run here. The static analysis only
# needs to read the assembly's IL (Cecil), which does not invoke that MSBuild check, so this script
# points the analyser straight at the already-restored package DLL in the local NuGet cache. The PoV
# under instances/ cannot be built or run in an unlicensed environment (see its result-summary.md).
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"          # repo root (contains ttt/nuget/)
ANALYZER_PROJ="$ROOT/ttt/nuget/Ttt.Analysis/Ttt.Analysis.csproj"

PKG="SixLabors.Fonts"
VERSION="3.2.1"

command -v dotnet >/dev/null 2>&1 || { echo "run-ttt.sh: dotnet not on PATH" >&2; exit 1; }

mkdir -p "$HERE/results"

# Analyse the cached lib DLL directly (restore first if the cache is cold).
NUGET_CACHE="${NUGET_PACKAGES:-$HOME/.nuget/packages}"
PKG_DIR="$NUGET_CACHE/$(echo "$PKG" | tr '[:upper:]' '[:lower:]')/$VERSION/lib"
if [ ! -d "$PKG_DIR" ]; then
    echo "restoring $PKG $VERSION into the NuGet cache..." >&2
    TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
    cat > "$TMP/r.csproj" <<EOF
<Project Sdk="Microsoft.NET.Sdk"><PropertyGroup><TargetFramework>net10.0</TargetFramework></PropertyGroup>
<ItemGroup><PackageReference Include="$PKG" Version="$VERSION" /></ItemGroup></Project>
EOF
    dotnet restore "$TMP/r.csproj" --packages "$NUGET_CACHE" >/dev/null 2>&1 || true
fi
DLL_DIR="$(ls -d "$PKG_DIR"/net*/ 2>/dev/null | sort -V | tail -1)"
[ -n "$DLL_DIR" ] && [ -f "$DLL_DIR/$PKG.dll" ] || { echo "run-ttt.sh: $PKG.dll not found under $PKG_DIR (restore the package first)" >&2; exit 1; }

dotnet build "$ANALYZER_PROJ" -c Release --nologo -v quiet >/dev/null
ANALYZER_DLL="$(find "$ROOT/ttt/nuget/Ttt.Analysis/bin/Release" -name 'ttt-dotnet.dll' -print -quit)"

dotnet "$ANALYZER_DLL" \
    --package "$DLL_DIR" --assembly "$PKG" \
    --entry-func Load --entry-func LoadFont --entry-func TryGetGlyphMetrics --entry-func GetGlyphMetrics \
    --target "$PKG@$VERSION" \
    --emit-json "$HERE/results/findings.json" 2>&1 | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
