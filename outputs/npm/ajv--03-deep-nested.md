# ajv — 03-deep-nested

- **pov**: `JSONSchema/npm/ajv/instances/03-deep-nested/pov`
- **timestamp**: 2026-08-17T10:24:42+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 20 is 18518 bytes, generated in 30ms and consumed in 77410ms
input at level 21 started
input at level 21 is 19443 bytes, generated in 35ms and consumed in 79283ms
input at level 22 started
input at level 22 is 20368 bytes, generated in 39ms and consumed in 82997ms
input at level 23 started
input at level 23 is 21293 bytes, generated in 27ms and consumed in 87555ms
input at level 24 started
input at level 24 is 22218 bytes, generated in 24ms and consumed in 101700ms
input at level 25 started
input at level 25 is 23143 bytes, generated in 30ms and consumed in 115092ms
input at level 26 started
...
RangeError: Maximum call stack size exceeded
    at validate0 (eval at compileSchema (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/index.js:89:30), <anonymous>:3:254)
    at validate0 (eval at compileSchema (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/index.js:89:30), <anonymous>:3:14344)
    at validate0 (eval at compileSchema (/Users/jens/Development/TTT2.0/experiments/JSONSchema/npm/ajv/node_modules/ajv/dist/compile/index.js:89:30), <anonymous>:3:14344)
```
