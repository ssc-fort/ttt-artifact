# yaml — 01-nested-flow-sequence

- **pov**: `YAML/npm/yaml/instances/01-nested-flow-sequence/pov`
- **timestamp**: 2026-09-21T18:48:55+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 10271 started
input at level 10272 started
input at level 10273 started
input at level 10274 started
input at level 10275 started
input at level 10276 started
input at level 10277 started
input at level 10278 started
input at level 10279 started
input at level 10280 started
input at level 10281 started
input at level 10282 started
...
YAMLParseError: Maximum call stack size exceeded at line 1, column 1550:

…[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[…
                                        ^
--- other exception stacktrace started here --- 
at input level 1633 (consumption)
YAMLParseError: Maximum call stack size exceeded at line 1, column 1550:

…[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[…
                                        ^

    at Composer.onError (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/composer.js:70:34)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:41:17)
    at Object.resolveFlowCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/resolve-flow-collection.js:94:19)
    at resolveCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:16:37)
    at Object.composeCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:59:16)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:34:42)
    at Object.resolveFlowCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/resolve-flow-collection.js:94:19)
    at resolveCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:16:37)
    at Object.composeCollection (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-collection.js:59:16)
    at composeNode (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/compose/compose-node.js:34:42)
--- other exception stacktrace ends here --- 
note: YAMLParseError first seen at level 1633 (consumption); earlier level(s) consumed cleanly
```
