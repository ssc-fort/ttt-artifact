#!/usr/bin/env bash
# Step 1 — run TTT on spring-expression and emit findings. Needs Maven Central.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; ROOT="$(cd "$HERE/../../../.." && pwd)"; cd "$ROOT/ttt/mvn"
[ -f target/ttt-analysis.jar ] || mvn -q -DskipTests package
mvn -q -DskipTests install
mvn -q -f "$HERE/bench/pom.xml" dependency:copy-dependencies -DoutputDirectory="$HERE/lib"
CP="$(printf '%s:' "$HERE"/lib/*.jar)"; JAR="$(ls "$HERE"/lib/spring-expression-*.jar | head -1)"
mkdir -p "$HERE/results"
{ java -Xmx8g -jar target/ttt-analysis.jar --process-dir "$JAR" \
    --entry-class org.springframework.expression.spel.standard.SpelExpressionParser --extra-cp "$CP" --all-classes \
    --emit-json "$HERE/results/findings.json" 2>&1 || true; } | tee "$HERE/results/ttt-analysis.txt"
echo "root analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
