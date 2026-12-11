# cbor-x — 03-big-length-string

- **pov**: `CBOR/npm/cbor-x/instances/03-big-length-string/pov`
- **timestamp**: 2026-08-17T10:17:36+1200
- **result**: other error (Error)
- **runner**: node

## trace

```
input at level 6908710 started
input at level 6908711 started
input at level 6908712 started
input at level 6908713 started
input at level 6908714 started
input at level 6908715 started
input at level 6908716 started
input at level 6908717 started
input at level 6908718 started
input at level 6908719 started
input at level 6908720 started
input at level 6908721 started
...
input at level 6908698 started
input at level 6908699 started
input at level 6908700 started
input at level 6908701 started
input at level 6908702 started
input at level 6908703 started
input at level 6908704 started
input at level 6908705 started
input at level 6908706 started
input at level 6908707 started
input at level 6908708 started
input at level 6908709 started
input at level 6908710 started
input at level 6908711 started
input at level 6908712 started
input at level 6908713 started
input at level 6908714 started
input at level 6908715 started
timeout reached
--- other exception stacktrace started here --- 
input at level 6908716 started
input at level 6908717 started
at input level 1 (consumption)
Error: JavaScript does not support arrays, maps, or strings with length over 4294967295
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:283:13)
    at checkedRead (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:206:16)
    at decode (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:167:10)
    at consume (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/instances/03-big-length-string/pov/main.js:9:26)
    at /Users/jens/Development/TTT2.0/npm/pov-runner.js:92:23
    at run (/Users/jens/Development/TTT2.0/npm/pov-runner.js:121:7)
    at Object.<anonymous> (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/instances/03-big-length-string/pov/main.js:11:1)
    at Module._compile (node:internal/modules/cjs/loader:1760:14)
    at Object..js (node:internal/modules/cjs/loader:1892:10)
    at Module.load (node:internal/modules/cjs/loader:1480:32)
--- other exception stacktrace ends here --- 
input at level 6908718 started
other error: Error (first seen at level 1, consumption)
input at level 6908719 started
input at level 6908720 started
input at level 6908721 started
--- other exception stacktrace started here --- 
input at level 6908716 started
input at level 6908717 started
at input level 1 (consumption)
Error: JavaScript does not support arrays, maps, or strings with length over 4294967295
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:283:13)
    at checkedRead (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:206:16)
    at decode (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:167:10)
    at consume (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/instances/03-big-length-string/pov/main.js:9:26)
    at /Users/jens/Development/TTT2.0/npm/pov-runner.js:92:23
    at run (/Users/jens/Development/TTT2.0/npm/pov-runner.js:121:7)
    at Object.<anonymous> (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/instances/03-big-length-string/pov/main.js:11:1)
    at Module._compile (node:internal/modules/cjs/loader:1760:14)
    at Object..js (node:internal/modules/cjs/loader:1892:10)
    at Module.load (node:internal/modules/cjs/loader:1480:32)
--- other exception stacktrace ends here --- 
other error: Error (first seen at level 1, consumption)
```
