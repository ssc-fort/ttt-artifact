# cbor — 04-flat-array

- **pov**: `CBOR/go/cbor/instances/04-flat-array/pov`
- **timestamp**: 2026-08-30T12:34:29+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 35,092,057 started
input at level 35,092,057 is 24 bytes, generated in 0ms and consumed in 0ms
input at level 35,092,058 started
input at level 35,092,058 is 24 bytes, generated in 0ms and consumed in 0ms
input at level 35,092,059 started
input at level 35,092,059 is 24 bytes, generated in 0ms and consumed in 0ms
input at level 35,092,060 started
input at level 35,092,060 is 24 bytes, generated in 0ms and consumed in 0ms
input at level 35,092,061 started
input at level 35,092,061 is 24 bytes, generated in 0ms and consumed in 0ms
input at level 35,092,062 started
input at level 35,092,062 is 24 bytes, generated in 0ms and consumed in 0ms
...
timeout reached
reached level 35092057
```
