#!/usr/bin/env bash
#
# Run the TTT static analysis against fontbox and emit machine-readable findings.
# (Requires Maven Central access to resolve Soot and to fetch fontbox.)
#
# NOTE on the entry class -- this is load-bearing. fontbox parses lazily, so composite-glyph
# outline resolution is NOT reachable from TTFParser.parse: using that entry class reports 17
# traversals and misses the finding entirely. TrueTypeFont exposes getPath, which is the real
# trigger. A wrong entry class yields a confident negative, not an error.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../.." && pwd)"
cd "$ROOT/ttt/mvn"

echo "[1/3] building the analyzer (if needed)…"
[ -f target/ttt-analysis.jar ] || mvn -q -DskipTests package

echo "[2/3] fetching fontbox + transitive deps into $HERE/jars/ …"
mkdir -p "$HERE/jars"
mvn -q -f "$HERE/instances/01-composite-glyph-dag/pov/pom.xml" \
    dependency:copy-dependencies -DoutputDirectory="$HERE/jars" -DincludeScope=runtime
JARS="$HERE/jars"
CP="$(printf '%s:' "$JARS"/*.jar)"
FONTBOX="$(ls "$JARS"/fontbox-*.jar | head -1)"

echo "[3/3] running TTT on $(basename "$FONTBOX") (entry: TrueTypeFont) …"
mkdir -p "$HERE/results"
{ java -Xmx8g -jar target/ttt-analysis.jar \
       --process-dir "$FONTBOX" \
       --entry-class org.apache.fontbox.ttf.TrueTypeFont \
       --extra-cp "$CP" \
       --emit-json "$HERE/results/findings.json" 2>&1 || true; } \
  | tee "$HERE/results/ttt-analysis.txt"

echo
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
echo "candidates: $HERE/results/FONTBOX-CANDIDATES.md"
echo "instances : $HERE/instances/<id>/result-summary.md  (+ pov/)"
