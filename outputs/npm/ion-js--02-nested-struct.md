# ion-js — 02-nested-struct

- **pov**: `Ion/npm/ion-js/instances/02-nested-struct/pov`
- **timestamp**: 2026-08-17T10:22:38+1200
- **result**: stackoverflow
- **runner**: node

## trace

```
input at level 2810 is 14051 bytes, generated in 13ms and consumed in 2236ms
input at level 2811 started
input at level 2811 is 14056 bytes, generated in 13ms and consumed in 2138ms
input at level 2812 started
input at level 2812 is 14061 bytes, generated in 12ms and consumed in 2170ms
input at level 2813 started
input at level 2813 is 14066 bytes, generated in 11ms and consumed in 2130ms
input at level 2814 started
input at level 2814 is 14071 bytes, generated in 11ms and consumed in 2337ms
input at level 2815 started
input at level 2815 is 14076 bytes, generated in 13ms and consumed in 2146ms
input at level 2816 started
...
RangeError: Maximum call stack size exceeded
    at ParserTextRaw._read_value (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/IonParserTextRaw.js:716:16)
    at ParserTextRaw._run (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/IonParserTextRaw.js:1440:16)
    at ParserTextRaw.next (/Users/jens/Development/TTT2.0/experiments/Ion/npm/ion-js/node_modules/ion-js/dist/commonjs/es6/IonParserTextRaw.js:574:18)
```
