# yaml — 02-nested-flow-mapping

- **pov**: `YAML/npm/yaml/instances/02-nested-flow-mapping/pov`
- **timestamp**: 2026-09-21T18:49:55+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 7208 started
input at level 7209 started
input at level 7210 started
input at level 7211 started
input at level 7212 started
input at level 7213 started
input at level 7214 started
input at level 7215 started
input at level 7216 started
input at level 7217 started
input at level 7218 started
input at level 7219 started
...
YAMLParseError: Maximum call stack size exceeded at line 1, column 5489:

…a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a:…
                                        ^
--- other exception stacktrace started here --- 
at input level 1446 (consumption)
YAMLParseError: Maximum call stack size exceeded at line 1, column 5489:

…a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a: {a:…
                                        ^

    at Composer.onError (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/composer.js:70:34)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:41:17)
    at Object.resolveFlowCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/resolve-flow-collection.js:145:19)
    at resolveCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:16:37)
    at Object.composeCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:59:16)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:34:42)
    at Object.resolveFlowCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/resolve-flow-collection.js:145:19)
    at resolveCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:16:37)
    at Object.composeCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:59:16)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:34:42)
--- other exception stacktrace ends here --- 
note: YAMLParseError first seen at level 1446 (consumption); earlier level(s) consumed cleanly
```
