# cbor — 02-nested-map

- **pov**: `CBOR/go/cbor/instances/02-nested-map/pov`
- **timestamp**: 2026-08-30T12:32:28+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 28 is 57 bytes, generated in 1ms and consumed in 7ms
input at level 29 started
input at level 29 is 59 bytes, generated in 1ms and consumed in 8ms
input at level 30 started
input at level 30 is 61 bytes, generated in 1ms and consumed in 7ms
input at level 31 started
input at level 31 is 63 bytes, generated in 1ms and consumed in 10ms
input at level 32 started
input at level 32 is 65 bytes, generated in 1ms and consumed in 9ms
input at level 33 started
input at level 34 started
input at level 35 started
...
timeout reached
reached level 35
--- other exception stacktrace started here --- 
at input level 33 (consumption)
*cbor.MaxNestedLevelError: cbor: exceeded max nested level 32
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 33: *cbor.MaxNestedLevelError
```
