# goldmark — 02-nested-brackets

- **pov**: `Markdown/go/goldmark/instances/02-nested-brackets/pov`
- **timestamp**: 2026-08-30T13:01:03+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 6,014 is 12,032 bytes, generated in 1ms and consumed in 26,269ms
input at level 6,015 started
input at level 6,015 is 12,034 bytes, generated in 1ms and consumed in 27,404ms
input at level 6,016 started
input at level 6,016 is 12,036 bytes, generated in 1ms and consumed in 18,716ms
input at level 6,017 started
input at level 6,017 is 12,038 bytes, generated in 1ms and consumed in 18,856ms
input at level 6,018 started
input at level 6,018 is 12,040 bytes, generated in 1ms and consumed in 19,056ms
input at level 6,019 started
input at level 6,019 is 12,042 bytes, generated in 1ms and consumed in 18,915ms
input at level 6,020 started
...
timeout reached
reached level 6020
```
