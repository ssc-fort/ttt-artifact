# json-gold — 04-framing-cycle

- **pov**: `json-ld/go/json-gold/instances/04-framing-cycle/pov`
- **timestamp**: 2026-08-30T12:51:42+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 8,374 is 491,921 bytes, generated in 989ms and consumed in 13,229ms
input at level 8,375 started
input at level 8,375 is 491,980 bytes, generated in 771ms and consumed in 13,173ms
input at level 8,376 started
input at level 8,376 is 492,039 bytes, generated in 728ms and consumed in 13,181ms
input at level 8,377 started
input at level 8,377 is 492,098 bytes, generated in 739ms and consumed in 13,303ms
input at level 8,378 started
input at level 8,378 is 492,157 bytes, generated in 694ms and consumed in 13,341ms
input at level 8,379 started
input at level 8,379 is 492,216 bytes, generated in 739ms and consumed in 13,030ms
input at level 8,380 started
...
timeout reached
reached level 8380
```
