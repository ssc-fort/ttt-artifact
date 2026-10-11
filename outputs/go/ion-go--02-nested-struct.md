# ion-go — 02-nested-struct

- **pov**: `Ion/go/ion-go/instances/02-nested-struct/pov`
- **timestamp**: 2026-08-30T12:44:37+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,744 is 474,401 bytes, generated in 31ms and consumed in 21,818ms
input at level 4,745 started
input at level 4,745 is 474,501 bytes, generated in 25ms and consumed in 28,631ms
input at level 4,746 started
input at level 4,746 is 474,601 bytes, generated in 24ms and consumed in 25,046ms
input at level 4,747 started
input at level 4,747 is 474,701 bytes, generated in 26ms and consumed in 25,268ms
input at level 4,748 started
input at level 4,748 is 474,801 bytes, generated in 822ms and consumed in 22,870ms
input at level 4,749 started
input at level 4,749 is 474,901 bytes, generated in 21ms and consumed in 20,952ms
input at level 4,750 started
...
timeout reached
reached level 4750
```
