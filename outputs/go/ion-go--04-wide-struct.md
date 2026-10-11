# ion-go — 04-wide-struct

- **pov**: `Ion/go/ion-go/instances/04-wide-struct/pov`
- **timestamp**: 2026-08-30T12:46:40+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,999 is 1,887,891 bytes, generated in 8,208ms and consumed in 51,454ms
input at level 2,000 started
input at level 2,000 is 1,888,891 bytes, generated in 8,468ms and consumed in 51,711ms
input at level 2,001 started
input at level 2,001 is 1,889,891 bytes, generated in 8,700ms and consumed in 50,107ms
input at level 2,002 started
input at level 2,002 is 1,890,891 bytes, generated in 8,614ms and consumed in 53,035ms
input at level 2,003 started
input at level 2,003 is 1,891,891 bytes, generated in 9,024ms and consumed in 53,219ms
input at level 2,004 started
input at level 2,004 is 1,892,891 bytes, generated in 8,632ms and consumed in 52,798ms
input at level 2,005 started
...
timeout reached
reached level 2005
```
