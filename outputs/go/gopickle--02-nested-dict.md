# gopickle — 02-nested-dict

- **pov**: `Pickle/go/gopickle/instances/02-nested-dict/pov`
- **timestamp**: 2026-08-30T13:10:11+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,671 is 48,358 bytes, generated in 15,968ms and consumed in 1,271ms
input at level 9,672 started
input at level 9,672 is 48,363 bytes, generated in 16,643ms and consumed in 1,396ms
input at level 9,673 started
input at level 9,673 is 48,368 bytes, generated in 16,360ms and consumed in 1,295ms
input at level 9,674 started
input at level 9,674 is 48,373 bytes, generated in 16,556ms and consumed in 1,334ms
input at level 9,675 started
input at level 9,675 is 48,378 bytes, generated in 15,647ms and consumed in 1,293ms
input at level 9,676 started
input at level 9,676 is 48,383 bytes, generated in 15,838ms and consumed in 1,208ms
input at level 9,677 started
...
timeout reached
reached level 9677
```
