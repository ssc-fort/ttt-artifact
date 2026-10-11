# gopickle — 01-nested-list

- **pov**: `Pickle/go/gopickle/instances/01-nested-list/pov`
- **timestamp**: 2026-08-30T13:09:11+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 36,230 is 72,461 bytes, generated in 47ms and consumed in 3,927ms
input at level 36,231 started
input at level 36,231 is 72,463 bytes, generated in 4ms and consumed in 3,921ms
input at level 36,232 started
input at level 36,232 is 72,465 bytes, generated in 4ms and consumed in 3,612ms
input at level 36,233 started
input at level 36,233 is 72,467 bytes, generated in 4ms and consumed in 3,809ms
input at level 36,234 started
input at level 36,234 is 72,469 bytes, generated in 3ms and consumed in 3,611ms
input at level 36,235 started
input at level 36,235 is 72,471 bytes, generated in 4ms and consumed in 3,176ms
input at level 36,236 started
...
timeout reached
reached level 36236
```
