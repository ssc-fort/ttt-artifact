# msgpack — 02-big-length-array

- **pov**: `MessagePack/pypi/msgpack/instances/02-big-length-array/pov`
- **timestamp**: 2026-08-13T10:46:21+1200
- **result**: other error (ValueError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/.venv/bin/python`)

## trace

```
input at level 40804878 started
input at level 40804879 started
input at level 40804880 started
input at level 40804881 started
input at level 40804882 started
input at level 40804883 started
input at level 40804884 started
input at level 40804885 started
input at level 40804886 started
input at level 40804887 started
input at level 40804888 started
input at level 40804889 started
...
input at level 40804865 started
input at level 40804866 started
input at level 40804867 started
input at level 40804868 started
input at level 40804869 started
input at level 40804870 started
input at level 40804871 started
input at level 40804872 started
input at level 40804873 started
input at level 40804874 started
input at level 40804875 started
input at level 40804876 started
input at level 40804877 started
input at level 40804878 started
input at level 40804879 started
input at level 40804880 started
input at level 40804881 started
input at level 40804882 started
input at level 40804883 started
input at level 40804884 started
input at level 40804885 started
input at level 40804886 started
input at level 40804887 started
input at level 40804888 started
input at level 40804889 started
timeout reached
reached level 40804888
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/02-big-length-array/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/02-big-length-array/pov/main.py", line 19, in consume
    msgpack.unpackb(data)
    ~~~~~~~~~~~~~~~^^^^^^
  File "msgpack/_unpacker.pyx", line 192, in msgpack._cmsgpack.unpackb
ValueError: 4294967295 exceeds max_array_len(5)
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/02-big-length-array/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/MessagePack/pypi/msgpack/instances/02-big-length-array/pov/main.py", line 19, in consume
    msgpack.unpackb(data)
    ~~~~~~~~~~~~~~~^^^^^^
  File "msgpack/_unpacker.pyx", line 192, in msgpack._cmsgpack.unpackb
ValueError: 4294967295 exceeds max_array_len(5)
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
```
