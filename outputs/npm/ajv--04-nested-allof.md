# ajv — 04-nested-allof

- **pov**: `JSONSchema/npm/ajv/instances/04-nested-allof/pov`
- **timestamp**: 2026-08-17T10:24:43+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 22 is 6602 bytes, generated in 33ms and consumed in 6260ms
input at level 23 started
input at level 23 is 6902 bytes, generated in 25ms and consumed in 9311ms
input at level 24 started
input at level 24 is 7202 bytes, generated in 24ms and consumed in 7649ms
input at level 25 started
input at level 25 is 7502 bytes, generated in 23ms and consumed in 7202ms
input at level 26 started
input at level 26 is 7802 bytes, generated in 22ms and consumed in 7580ms
input at level 27 started
input at level 27 is 8102 bytes, generated in 25ms and consumed in 7618ms
input at level 28 started
...
RangeError: Maximum call stack size exceeded
    at addCodeArg (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/codegen/code.js:81:14)
    at _ (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/codegen/code.js:60:9)
    at schemaRefOrVal (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/util.js:61:29)
```
