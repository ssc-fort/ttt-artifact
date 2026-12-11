# protobufjs — 01-nested-groups

- **pov**: `Protobuf/npm/protobufjs/instances/01-nested-groups/pov`
- **timestamp**: 2026-08-17T10:28:44+1200
- **result**: timeout
- **runner**: node

## trace

```
input at level 123368 started
input at level 123369 started
input at level 123370 started
input at level 123371 started
input at level 123372 started
input at level 123373 started
input at level 123374 started
input at level 123375 started
input at level 123376 started
input at level 123377 started
input at level 123378 started
input at level 123379 started
...
timeout reached
--- other exception stacktrace started here --- 
at input level 2 (consumption)
Error: max depth exceeded
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:747:15)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
    at Reader.skipType (/Users/jens/Development/TTT2.0/experiments/Protobuf/npm/protobufjs/node_modules/protobufjs/src/reader.js:772:22)
--- other exception stacktrace ends here --- 
note: Error first seen at level 2 (consumption); earlier level(s) consumed cleanly
```
