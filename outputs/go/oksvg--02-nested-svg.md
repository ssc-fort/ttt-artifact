# oksvg — 02-nested-svg

- **pov**: `SVG/go/oksvg/instances/02-nested-svg/pov`
- **timestamp**: 2026-08-30T13:19:20+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,351 is 957,273 bytes, generated in 164ms and consumed in 29,539ms
input at level 4,352 started
input at level 4,352 is 957,493 bytes, generated in 42ms and consumed in 27,938ms
input at level 4,353 started
input at level 4,353 is 957,713 bytes, generated in 187ms and consumed in 29,294ms
input at level 4,354 started
input at level 4,354 is 957,933 bytes, generated in 56ms and consumed in 27,770ms
input at level 4,355 started
input at level 4,355 is 958,153 bytes, generated in 184ms and consumed in 29,433ms
input at level 4,356 started
input at level 4,356 is 958,373 bytes, generated in 69ms and consumed in 27,282ms
input at level 4,357 started
...
timeout reached
reached level 4357
```
