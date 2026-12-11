# cbor-x — 02-nested-map

- **pov**: `CBOR/npm/cbor-x/instances/02-nested-map/pov`
- **timestamp**: 2026-08-17T10:17:35+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 7234 is 14469 bytes, generated in 6ms and consumed in 358ms
input at level 7235 started
input at level 7235 is 14471 bytes, generated in 6ms and consumed in 370ms
input at level 7236 started
input at level 7236 is 14473 bytes, generated in 6ms and consumed in 368ms
input at level 7237 started
input at level 7237 is 14475 bytes, generated in 8ms and consumed in 414ms
input at level 7238 started
input at level 7238 is 14477 bytes, generated in 8ms and consumed in 358ms
input at level 7239 started
input at level 7239 is 14479 bytes, generated in 7ms and consumed in 355ms
input at level 7240 started
...
RangeError: Maximum call stack size exceeded
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:243:14)
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:388:57)
    at read (/Users/jens/Development/TTT2.0/experiments/CBOR/npm/cbor-x/node_modules/cbor-x/dist/node.cjs:388:68)
```
