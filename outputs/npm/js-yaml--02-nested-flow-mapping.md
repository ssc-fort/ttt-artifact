# js-yaml — 02-nested-flow-mapping

- **pov**: `YAML/npm/js-yaml/instances/02-nested-flow-mapping/pov`
- **timestamp**: 2026-08-17T10:35:45+1200
- **result**: timeout
- **runner**: node

## trace

```
input at level 151360 started
input at level 151361 started
input at level 151362 started
input at level 151363 started
input at level 151364 started
input at level 151365 started
input at level 151366 started
input at level 151367 started
input at level 151368 started
input at level 151369 started
input at level 151370 started
input at level 151371 started
...
timeout reached
--- other exception stacktrace started here --- 
at input level 99 (consumption)
YAMLException: nesting exceeded maxDepth (100) (1:394)

 1 |  ... : {a: {a: {a: {a: {a: {a: {a: {a: 1}}}}}}}}}}}}}}}}}}}}}}}}}}}} ...
-----------------------------------------^
    at generateError (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:197:10)
    at throwError (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:201:9)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1422:5)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:831:5)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:842:7)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:842:7)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:842:7)
--- other exception stacktrace ends here --- 
note: YAMLException first seen at level 99 (consumption); earlier level(s) consumed cleanly
```
