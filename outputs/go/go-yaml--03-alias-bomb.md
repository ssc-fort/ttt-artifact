# go-yaml — 03-alias-bomb

- **pov**: `YAML/go/go-yaml/instances/03-alias-bomb/pov`
- **timestamp**: 2026-08-30T13:36:47+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,517 is 131,071 bytes, generated in 468ms and consumed in 29,170ms
input at level 4,518 started
input at level 4,518 is 131,101 bytes, generated in 489ms and consumed in 28,350ms
input at level 4,519 started
input at level 4,519 is 131,131 bytes, generated in 473ms and consumed in 29,611ms
input at level 4,520 started
input at level 4,520 is 131,161 bytes, generated in 469ms and consumed in 28,611ms
input at level 4,521 started
input at level 4,521 is 131,191 bytes, generated in 474ms and consumed in 29,428ms
input at level 4,522 started
input at level 4,522 is 131,221 bytes, generated in 467ms and consumed in 29,481ms
input at level 4,523 started
...
timeout reached
reached level 4523
```
