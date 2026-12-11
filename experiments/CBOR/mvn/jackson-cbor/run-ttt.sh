#!/usr/bin/env bash
# Step 1 — run TTT on jackson-cbor using MULTIPLE parse-path entry classes, concatenated into one
# ttt-analysis.txt. (was 'CBORFactory' (0 traversals); now ObjectMapper.readTree (databind recursion) + CBORParser.) Needs Maven Central.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; ROOT="$(cd "$HERE/../../../.." && pwd)"; cd "$ROOT/ttt/mvn"
[ -f target/ttt-analysis.jar ] || mvn -q -DskipTests package
mvn -q -DskipTests install
mvn -q -f "$HERE/bench/pom.xml" dependency:copy-dependencies -DoutputDirectory="$HERE/lib"
CP="$(printf '%s:' "$HERE"/lib/*.jar)"

# jars to analyse: the target library plus any jar that holds an entry class (e.g. jackson-databind)
PROCESS=""
for g in jackson-dataformat-cbor-*.jar jackson-databind-*.jar jackson-core-*.jar; do for j in "$HERE"/lib/$g; do [ -f "$j" ] && PROCESS="$PROCESS:$j"; done; done
PROCESS="${PROCESS#:}"

# parse-path entry classes (one analysis run each; classes not present in the jars are skipped)
ENTRIES=(
  "com.fasterxml.jackson.databind.ObjectMapper"
  "com.fasterxml.jackson.dataformat.cbor.CBORParser"
)

mkdir -p "$HERE/results"
# ONE analyzer run over the UNION of entry classes: topology/traversal are computed once, triggers
# cover all entry points (no per-entry report concatenation).
ARGS=(); for EC in "${ENTRIES[@]}"; do ARGS+=(--entry-class "$EC"); done
{ java -Xmx8g -jar target/ttt-analysis.jar --process-dir "$PROCESS" "${ARGS[@]}" \
    --extra-cp "$CP" --all-classes \
    --emit-json "$HERE/results/findings.json" 2>&1 || true; } | tee "$HERE/results/ttt-analysis.txt"
echo "root analysis (single run, ${#ENTRIES[@]} entry classes) -> $HERE/results/{ttt-analysis.txt, findings.json}"
