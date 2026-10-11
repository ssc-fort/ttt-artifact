# pdfcpu — 01-nested-array

- **pov**: `PDF/go/pdfcpu/instances/01-nested-array/pov`
- **timestamp**: 2026-08-30T13:06:07+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 59,331 is 2,373,619 bytes, generated in 509ms and consumed in 1,041ms
input at level 59,332 started
input at level 59,332 is 2,373,659 bytes, generated in 452ms and consumed in 1,438ms
input at level 59,333 started
input at level 59,333 is 2,373,699 bytes, generated in 725ms and consumed in 1,244ms
input at level 59,334 started
input at level 59,334 is 2,373,739 bytes, generated in 349ms and consumed in 1,394ms
input at level 59,335 started
input at level 59,335 is 2,373,779 bytes, generated in 415ms and consumed in 1,309ms
input at level 59,336 started
input at level 59,336 is 2,373,819 bytes, generated in 481ms and consumed in 1,113ms
input at level 59,337 started
...
timeout reached
reached level 59337
```
