# msgpack — 01-nested-array

- **pov**: `MessagePack/pypi/msgpack/instances/01-nested-array/pov`
- **timestamp**: 2026-08-13T10:45:21+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/.venv/bin/python`)

## trace

```
input at level 31014 started
input at level 31015 started
input at level 31016 started
input at level 31017 started
input at level 31018 started
input at level 31019 started
input at level 31020 started
input at level 31021 started
input at level 31022 started
input at level 31023 started
input at level 31024 started
input at level 31025 started
...
timeout reached
reached level 31024
--- other exception stacktrace started here --- 
at input level 1024 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/01-nested-array/pov/main.py", line 79, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/01-nested-array/pov/main.py", line 22, in consume
    msgpack.unpackb(data)
    ~~~~~~~~~~~~~~~^^^^^^
  File "msgpack/_unpacker.pyx", line 208, in msgpack._cmsgpack.unpackb
msgpack.exceptions.StackError
--- other exception stacktrace ends here --- 
note: StackError first seen at level 1024 (consumption); earlier level(s) consumed cleanly
```
