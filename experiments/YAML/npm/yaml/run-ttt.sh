#!/usr/bin/env bash
# Jelly-backed JS TTT analysis (ttt/npm/ttt_js.js: @babel topology + @cs-au-dk/jelly call graph for
# recursion & trigger) on the npm package "yaml" (eemeli/yaml), writing this directory's results/{ttt-analysis.txt, findings.json}. Needs node + npm. Instances are added separately.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"          # repo root (contains ttt/npm/)
ANALYZER="$ROOT/ttt/npm/ttt_js.js"
PKG="yaml"

[ -x "$ROOT/ttt/npm/node_modules/.bin/jelly" ] || (cd "$ROOT/ttt/npm" && npm install --no-audit --no-fund >/dev/null 2>&1)
[ -d "$HERE/node_modules/$PKG" ] || (cd "$HERE" && npm install --no-audit --no-fund >/dev/null 2>&1)

mkdir -p "$HERE/results"

SRC="$(node -e 'const path=require("path");try{process.stdout.write(path.dirname(require.resolve(process.argv[1],{paths:[process.argv[2]]})))}catch(e){process.stdout.write(process.argv[2]+"/node_modules/"+process.argv[1])}' "$PKG" "$HERE")"

node "$ANALYZER" --package "$SRC" --entry-func parse --entry-func parseDocument --entry-func parseAllDocuments --emit-json "$HERE/results/findings.json" | tee "$HERE/results/ttt-analysis.txt"
echo "analysis -> $HERE/results/{ttt-analysis.txt, findings.json}"
