# cbor-x — 01-nested-array

- **pov**: `CBOR/npm/cbor-x/instances/01-nested-array/pov`
- **timestamp**: 2026-08-17T10:17:34+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 8442 is 8443 bytes, generated in 3ms and consumed in 73ms
input at level 8443 started
input at level 8443 is 8444 bytes, generated in 3ms and consumed in 84ms
input at level 8444 started
input at level 8444 is 8445 bytes, generated in 3ms and consumed in 73ms
input at level 8445 started
input at level 8445 is 8446 bytes, generated in 3ms and consumed in 74ms
input at level 8446 started
input at level 8446 is 8447 bytes, generated in 3ms and consumed in 73ms
input at level 8447 started
input at level 8447 is 8448 bytes, generated in 3ms and consumed in 74ms
input at level 8448 started
...
RangeError: Maximum call stack size exceeded
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:243:14)
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:381:47)
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:381:47)
```
