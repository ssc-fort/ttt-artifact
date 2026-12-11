# smol-toml — 01-nested-array

- **pov**: `TOML/npm/smol-toml/instances/01-nested-array/pov`
- **timestamp**: 2026-08-17T10:32:44+1200
- **result**: timeout
- **runner**: node

## trace

```
input at level 162448 started
input at level 162449 started
input at level 162450 started
input at level 162451 started
input at level 162452 started
input at level 162453 started
input at level 162454 started
input at level 162455 started
input at level 162456 started
input at level 162457 started
input at level 162458 started
input at level 162459 started
...
timeout reached
--- other exception stacktrace started here --- 
at input level 1001 (consumption)
Error: Invalid TOML document: document contains excessively nested structures. aborting.

1:  a = [[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[[1]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]]
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                ^

    at extractValue (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:342:23)
    at parseArray (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:484:12)
    at extractValue (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:346:26)
    at parseArray (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:484:12)
    at extractValue (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:346:26)
    at parseArray (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:484:12)
    at extractValue (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:346:26)
    at parseArray (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:484:12)
    at extractValue (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:346:26)
    at parseArray (/Users/jens/Development/TTT2.0/experiments/TOML/npm/smol-toml/node_modules/smol-toml/dist/index.cjs:484:12)
--- other exception stacktrace ends here --- 
note: TomlError first seen at level 1001 (consumption); earlier level(s) consumed cleanly
```
