# yaml — 03-alias-bomb

- **pov**: `YAML/npm/yaml/instances/03-alias-bomb/pov`
- **timestamp**: 2026-09-21T18:50:55+1200
- **result**: timeout
- **runner**: node

## trace

```
input at level 2379 started
input at level 2380 started
input at level 2381 started
input at level 2382 started
input at level 2383 started
input at level 2384 started
input at level 2385 started
input at level 2386 started
input at level 2387 started
input at level 2388 started
input at level 2389 started
input at level 2390 started
...
timeout reached
--- other exception stacktrace started here --- 
at input level 5 (consumption)
ReferenceError: Excessive alias count indicates a resource exhaustion attack
    at Alias.toJSON (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/nodes/Alias.js:76:23)
    at Object.toJS (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/nodes/toJS.js:22:26)
    at Object.addPairToJSMap (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/nodes/addPairToJSMap.js:25:34)
    at YAMLMap.toJSON (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/nodes/YAMLMap.js:124:28)
    at Object.toJS (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/nodes/toJS.js:22:26)
    at Document.toJS (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/doc/Document.js:302:26)
    at Object.parse (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/node_modules/.pnpm/yaml@2.9.0/node_modules/yaml/dist/public-api.js:78:16)
    at consume (/Users/rasheesh/projects/ttt2.0/experiments/YAML/npm/yaml/instances/03-alias-bomb/pov/main.js:12:31)
    at /Users/rasheesh/projects/ttt2.0/npm/pov-runner.js:92:23
    at run (/Users/rasheesh/projects/ttt2.0/npm/pov-runner.js:121:7)
--- other exception stacktrace ends here --- 
note: ReferenceError first seen at level 5 (consumption); earlier level(s) consumed cleanly
```
