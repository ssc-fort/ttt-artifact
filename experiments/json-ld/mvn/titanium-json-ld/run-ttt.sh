#!/usr/bin/env bash
#
# Step 1 — run the TTT static analysis against titanium-json-ld and emit findings.
# (Requires Maven Central access to resolve Soot and to fetch titanium.)
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"
cd "$ROOT/ttt/mvn"

echo "[1/3] building + installing the analyzer (if needed)…"
[ -f target/ttt-analysis.jar ] || mvn -q -DskipTests package
mvn -q -DskipTests install       # so the bench can resolve the harness artifact too

echo "[2/3] fetching titanium + deps into experiments/json-ld/mvn/titanium-json-ld/lib/ …"
mvn -q -f "$HERE/bench/pom.xml" dependency:copy-dependencies -DoutputDirectory="$HERE/lib"
LIB="$HERE/lib"
CP="$(printf '%s:' "$LIB"/*.jar)"
TITAN="$(ls "$LIB"/titanium-json-ld-*.jar | head -1)"

echo "[3/3] running TTT on titanium (entry: JsonLd) … this can take a few minutes"
mkdir -p "$HERE/results"
{ java -Xmx8g -jar target/ttt-analysis.jar \
       --process-dir "$TITAN" \
       --entry-class com.apicatalog.jsonld.JsonLd \
       --extra-cp "$CP" --all-classes \
       --emit-json "$HERE/results/findings.json" 2>&1 || true; } \
  | tee "$HERE/results/ttt-analysis.txt"

echo
echo "root analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
echo "candidate amplifiers -> $HERE/results/JSONLD-CANDIDATES.md"
echo "each candidate has a folder under $HERE/instances/<id>/"
