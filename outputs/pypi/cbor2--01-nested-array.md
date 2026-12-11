# cbor2 — 01-nested-array

- **pov**: `CBOR/pypi/cbor2/instances/01-nested-array/pov`
- **timestamp**: 2026-08-13T10:23:20+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/.venv/bin/python`)

## trace

```
input at level 179678 started
input at level 179679 started
input at level 179680 started
input at level 179681 started
input at level 179682 started
input at level 179683 started
input at level 179684 started
input at level 179685 started
input at level 179686 started
input at level 179687 started
input at level 179688 started
input at level 179689 started
...
timeout reached
reached level 179689
--- other exception stacktrace started here --- 
at input level 401 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/01-nested-array/pov/main.py", line 89, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/01-nested-array/pov/main.py", line 32, in consume
    cbor2.loads(data)
    ~~~~~~~~~~~^^^^^^
cbor2.CBORDecodeError: maximum container nesting depth (400) exceeded
--- other exception stacktrace ends here --- 
note: CBORDecodeError first seen at level 401 (consumption); earlier level(s) consumed cleanly
```
