#!/usr/bin/env bash
# Run TTT on protobuf-java (com.google.protobuf:protobuf-java:4.35.1). Entry: CodedInputStream / UnknownFieldSet.
# NOTE: PoVs for this library are generated AFTER this analysis (TTT-informed). Run this first, then hand back.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; ROOT="$(cd "$HERE/../../../.." && pwd)"; cd "$ROOT/ttt/mvn"
[ -f target/ttt-analysis.jar ] || mvn -q -DskipTests package
mvn -q -DskipTests install
mvn -q -f "$HERE/bench/pom.xml" dependency:copy-dependencies -DoutputDirectory="$HERE/lib"
CP="$(printf '%s:' "$HERE"/lib/*.jar)"
PROCESS=""
for j in "$HERE"/lib/*.jar; do case "$(basename "$j")" in ttt-analysis-*.jar|junit-*.jar|apiguardian-*.jar|opentest4j-*.jar) ;; *) PROCESS="$PROCESS:$j" ;; esac; done
PROCESS="${PROCESS#:}"
ENTRIES=(
  "com.google.protobuf.CodedInputStream"
  "com.google.protobuf.UnknownFieldSet"
)
mkdir -p "$HERE/results"
ARGS=(); for EC in "${ENTRIES[@]}"; do ARGS+=(--entry-class "$EC"); done
{ java -Xmx8g -jar target/ttt-analysis.jar --process-dir "$PROCESS" "${ARGS[@]}"     --extra-cp "$CP" --all-classes --emit-json "$HERE/results/findings.json" 2>&1 || true; } | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
