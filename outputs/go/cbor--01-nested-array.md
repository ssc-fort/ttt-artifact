# cbor — 01-nested-array

- **pov**: `CBOR/go/cbor/instances/01-nested-array/pov`
- **timestamp**: 2026-08-30T12:31:27+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 28 is 29 bytes, generated in 0ms and consumed in 3ms
input at level 29 started
input at level 29 is 30 bytes, generated in 0ms and consumed in 33ms
input at level 30 started
input at level 30 is 31 bytes, generated in 0ms and consumed in 10ms
input at level 31 started
input at level 31 is 32 bytes, generated in 0ms and consumed in 4ms
input at level 32 started
input at level 32 is 33 bytes, generated in 0ms and consumed in 5ms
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
