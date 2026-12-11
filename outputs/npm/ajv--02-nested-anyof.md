# ajv — 02-nested-anyof

- **pov**: `JSONSchema/npm/ajv/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-17T10:24:42+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 12 is 3602 bytes, generated in 15ms and consumed in 11279ms
input at level 13 started
input at level 13 is 3902 bytes, generated in 16ms and consumed in 11599ms
input at level 14 started
input at level 14 is 4202 bytes, generated in 22ms and consumed in 12253ms
input at level 15 started
input at level 15 is 4502 bytes, generated in 25ms and consumed in 12267ms
input at level 16 started
input at level 16 is 4802 bytes, generated in 17ms and consumed in 12397ms
input at level 17 started
input at level 17 is 5102 bytes, generated in 16ms and consumed in 12434ms
input at level 18 started
...
RangeError: Maximum call stack size exceeded
    at addCodeArg (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/codegen/code.js:81:14)
    at _ (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/codegen/code.js:60:9)
    at schemaRefOrVal (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/util.js:61:29)
```
