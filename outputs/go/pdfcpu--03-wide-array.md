# pdfcpu — 03-wide-array

- **pov**: `PDF/go/pdfcpu/instances/03-wide-array/pov`
- **timestamp**: 2026-08-30T13:08:10+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 2,400 is 960,379 bytes, generated in 120ms and consumed in 49,402ms
input at level 2,401 started
input at level 2,401 is 960,779 bytes, generated in 78ms and consumed in 48,618ms
input at level 2,402 started
input at level 2,402 is 961,179 bytes, generated in 120ms and consumed in 48,580ms
input at level 2,403 started
input at level 2,403 is 961,579 bytes, generated in 142ms and consumed in 52,477ms
input at level 2,404 started
input at level 2,404 is 961,979 bytes, generated in 91ms and consumed in 51,907ms
input at level 2,405 started
input at level 2,405 is 962,379 bytes, generated in 209ms and consumed in 54,115ms
input at level 2,406 started
...
timeout reached
reached level 2406
```
