# js-yaml — 01-nested-flow-sequence

- **pov**: `YAML/npm/js-yaml/instances/01-nested-flow-sequence/pov`
- **timestamp**: 2026-08-17T10:34:45+1200
- **result**: timeout
- **runner**: node

## trace

```
input at level 195032 started
input at level 195033 started
input at level 195034 started
input at level 195035 started
input at level 195036 started
input at level 195037 started
input at level 195038 started
input at level 195039 started
input at level 195040 started
input at level 195041 started
input at level 195042 started
input at level 195043 started
...
timeout reached
--- other exception stacktrace started here --- 
at input level 100 (consumption)
YAMLException: nesting exceeded maxDepth (100) (1:100)

 1 |  ... [[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]] ...
-----------------------------------------^
    at generateError (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:197:10)
    at throwError (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:201:9)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1422:5)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:831:5)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:831:5)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:831:5)
    at composeNode (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:1508:11)
    at readFlowCollection (/Users/jens/Development/TTT2.0/experiments/YAML/npm/js-yaml/node_modules/js-yaml/lib/loader.js:831:5)
--- other exception stacktrace ends here --- 
note: YAMLException first seen at level 100 (consumption); earlier level(s) consumed cleanly
```
