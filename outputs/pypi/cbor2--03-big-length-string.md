# cbor2 — 03-big-length-string

- **pov**: `CBOR/pypi/cbor2/instances/03-big-length-string/pov`
- **timestamp**: 2026-08-13T10:25:20+1200
- **result**: other error (CBORDecodeEOF)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/.venv/bin/python`)

## trace

```
input at level 28750228 started
input at level 28750229 started
input at level 28750230 started
input at level 28750231 started
input at level 28750232 started
input at level 28750233 started
input at level 28750234 started
input at level 28750235 started
input at level 28750236 started
input at level 28750237 started
input at level 28750238 started
input at level 28750239 started
...
input at level 28750214 started
input at level 28750215 started
input at level 28750216 started
input at level 28750217 started
input at level 28750218 started
input at level 28750219 started
input at level 28750220 started
input at level 28750221 started
input at level 28750222 started
input at level 28750223 started
input at level 28750224 started
input at level 28750225 started
input at level 28750226 started
input at level 28750227 started
input at level 28750228 started
input at level 28750229 started
input at level 28750230 started
input at level 28750231 started
input at level 28750232 started
input at level 28750233 started
input at level 28750234 started
input at level 28750235 started
input at level 28750236 started
input at level 28750237 started
input at level 28750238 started
input at level 28750239 started
timeout reached
reached level 28750230
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/03-big-length-string/pov/main.py", line 89, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/03-big-length-string/pov/main.py", line 32, in consume
    cbor2.loads(data)
    ~~~~~~~~~~~^^^^^^
cbor2.CBORDecodeEOF: premature end of stream (expected to read at least 65534 bytes, got 0 instead)
--- other exception stacktrace ends here --- 
other error: CBORDecodeEOF (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/03-big-length-string/pov/main.py", line 89, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/03-big-length-string/pov/main.py", line 32, in consume
    cbor2.loads(data)
    ~~~~~~~~~~~^^^^^^
cbor2.CBORDecodeEOF: premature end of stream (expected to read at least 65534 bytes, got 0 instead)
--- other exception stacktrace ends here --- 
other error: CBORDecodeEOF (first seen at level 1, consumption)
```
