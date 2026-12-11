# protobuf — 01-nested-groups

- **pov**: `Protobuf/pypi/protobuf/instances/01-nested-groups/pov`
- **timestamp**: 2026-08-13T10:53:22+1200
- **result**: other error (DecodeError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/Protobuf/pypi/protobuf/.venv/bin/python`)

## trace

```
input at level 102265 started
input at level 102266 started
input at level 102267 started
input at level 102268 started
input at level 102269 started
input at level 102270 started
input at level 102271 started
input at level 102272 started
input at level 102273 started
input at level 102274 started
input at level 102275 started
input at level 102276 started
...
input at level 102251 started
input at level 102252 started
input at level 102253 started
input at level 102254 started
input at level 102255 started
input at level 102256 started
input at level 102257 started
input at level 102258 started
input at level 102259 started
input at level 102260 started
input at level 102261 started
input at level 102262 started
input at level 102263 started
input at level 102264 started
input at level 102265 started
input at level 102266 started
input at level 102267 started
input at level 102268 started
input at level 102269 started
input at level 102270 started
input at level 102271 started
input at level 102272 started
input at level 102273 started
input at level 102274 started
input at level 102275 started
timeout reached
reached level 102275
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/Protobuf/pypi/protobuf/instances/01-nested-groups/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/Protobuf/pypi/protobuf/instances/01-nested-groups/pov/main.py", line 19, in consume
    empty_pb2.Empty().ParseFromString(data)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^
google.protobuf.message.DecodeError: Error parsing message with type 'google.protobuf.Empty': Wire format was corrupt
--- other exception stacktrace ends here --- 
other error: DecodeError (first seen at level 1, consumption)
input at level 102276 started
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/Protobuf/pypi/protobuf/instances/01-nested-groups/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/Protobuf/pypi/protobuf/instances/01-nested-groups/pov/main.py", line 19, in consume
    empty_pb2.Empty().ParseFromString(data)
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^
google.protobuf.message.DecodeError: Error parsing message with type 'google.protobuf.Empty': Wire format was corrupt
--- other exception stacktrace ends here --- 
other error: DecodeError (first seen at level 1, consumption)
```
