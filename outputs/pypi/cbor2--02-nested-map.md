# cbor2 — 02-nested-map

- **pov**: `CBOR/pypi/cbor2/instances/02-nested-map/pov`
- **timestamp**: 2026-08-13T10:24:20+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/.venv/bin/python`)

## trace

```
input at level 23035 started
input at level 23036 started
input at level 23037 started
input at level 23038 started
input at level 23039 started
input at level 23040 started
input at level 23041 started
input at level 23042 started
input at level 23043 started
input at level 23044 started
input at level 23045 started
input at level 23046 started
...
timeout reached
reached level 23046
--- other exception stacktrace started here --- 
at input level 401 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/02-nested-map/pov/main.py", line 92, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/CBOR/pypi/cbor2/instances/02-nested-map/pov/main.py", line 35, in consume
    cbor2.loads(data)
    ~~~~~~~~~~~^^^^^^
cbor2.CBORDecodeError: maximum container nesting depth (400) exceeded
--- other exception stacktrace ends here --- 
note: CBORDecodeError first seen at level 401 (consumption); earlier level(s) consumed cleanly
```
