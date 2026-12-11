#!/usr/bin/env bash
#
# Step 2 — generate depth-parameterised inputs g(n) for n = 1..MAX (default 20).
# Writes nested-<n>.docx (recursion candidate) and flat-<n>.docx (linear control) so the
# payloads can be inspected or fed to POI directly. Pure JDK (no POI needed to generate).
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAX="${1:-20}"
SRC="$HERE/bench/src/main/java/io/github/ssc_fort/experiments/poi/mvn/poi-ooxml/PoiGenerators.java"
CLS="$HERE/results/gen-classes"
OUT="$HERE/results/inputs"
mkdir -p "$CLS" "$OUT"

echo "compiling generator…"
javac -d "$CLS" "$SRC"

echo "generating inputs for depths 1..$MAX …"
for n in $(seq 1 "$MAX"); do
    java -cp "$CLS" io.github.ssc_fort.experiments.poi.PoiGenerators "$OUT" "$n" >/dev/null
done
echo "inputs -> $OUT   (nested-<n>.docx, flat-<n>.docx)"
ls -1 "$OUT" | head
