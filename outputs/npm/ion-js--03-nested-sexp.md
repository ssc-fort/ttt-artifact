# ion-js — 03-nested-sexp

- **pov**: `Ion/npm/ion-js/instances/03-nested-sexp/pov`
- **timestamp**: 2026-08-17T10:22:41+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 248 is 9921 bytes, generated in 9ms and consumed in 4990ms
input at level 249 started
input at level 249 is 9961 bytes, generated in 9ms and consumed in 5365ms
input at level 250 started
input at level 250 is 10001 bytes, generated in 10ms and consumed in 5033ms
input at level 251 started
input at level 251 is 10041 bytes, generated in 9ms and consumed in 4937ms
input at level 252 started
input at level 252 is 10081 bytes, generated in 10ms and consumed in 5088ms
input at level 253 started
input at level 253 is 10121 bytes, generated in 9ms and consumed in 5040ms
input at level 254 started
...
RangeError: Maximum call stack size exceeded
    at _loadValue (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/dom/index.js:61:20)
    at _loadSequence (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/dom/index.js:130:23)
    at _loadSExpression (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/dom/index.js:124:42)
```
