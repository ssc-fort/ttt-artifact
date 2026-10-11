# ion-go — 01-nested-list

- **pov**: `Ion/go/ion-go/instances/01-nested-list/pov`
- **timestamp**: 2026-08-30T12:43:36+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 8,562 is 342,481 bytes, generated in 18ms and consumed in 16,113ms
input at level 8,563 started
input at level 8,563 is 342,521 bytes, generated in 42ms and consumed in 12,064ms
input at level 8,564 started
input at level 8,564 is 342,561 bytes, generated in 19ms and consumed in 10,140ms
input at level 8,565 started
input at level 8,565 is 342,601 bytes, generated in 21ms and consumed in 20,420ms
input at level 8,566 started
input at level 8,566 is 342,641 bytes, generated in 18ms and consumed in 10,067ms
input at level 8,567 started
input at level 8,567 is 342,681 bytes, generated in 20ms and consumed in 10,185ms
input at level 8,568 started
...
timeout reached
reached level 8568
```
