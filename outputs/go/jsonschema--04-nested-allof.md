# jsonschema — 04-nested-allof

- **pov**: `JSONSchema/go/jsonschema/instances/04-nested-allof/pov`
- **timestamp**: 2026-08-30T12:59:01+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 20 is 1,331 bytes, generated in 5ms and consumed in 663,094ms
input at level 21 started
input at level 21 is 1,395 bytes, generated in 38ms and consumed in 1,343,780ms
input at level 22 started
input at level 22 is 1,459 bytes, generated in 5ms and consumed in 2,702,097ms
input at level 23 started
input at level 23 is 1,523 bytes, generated in 6ms and consumed in 5,448,325ms
input at level 24 started
input at level 24 is 1,587 bytes, generated in 6ms and consumed in 10,980,076ms
input at level 25 started
input at level 25 is 1,651 bytes, generated in 6ms and consumed in 22,247,829ms
input at level 26 started
...
timeout reached
reached level 26
```
