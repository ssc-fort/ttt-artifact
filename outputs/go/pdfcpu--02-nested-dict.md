# pdfcpu — 02-nested-dict

- **pov**: `PDF/go/pdfcpu/instances/02-nested-dict/pov`
- **timestamp**: 2026-08-30T13:07:09+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,180 is 212,778 bytes, generated in 136,982ms and consumed in 310ms
input at level 1,181 started
input at level 1,181 is 212,958 bytes, generated in 136,569ms and consumed in 168ms
input at level 1,182 started
input at level 1,182 is 213,138 bytes, generated in 136,648ms and consumed in 297ms
input at level 1,183 started
input at level 1,183 is 213,318 bytes, generated in 137,901ms and consumed in 257ms
input at level 1,184 started
input at level 1,184 is 213,498 bytes, generated in 138,837ms and consumed in 221ms
input at level 1,185 started
input at level 1,185 is 213,678 bytes, generated in 138,288ms and consumed in 323ms
input at level 1,186 started
...
timeout reached
reached level 1186
```
