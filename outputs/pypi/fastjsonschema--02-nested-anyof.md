# fastjsonschema — 02-nested-anyof

- **pov**: `JSONSchema/pypi/fastjsonschema/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-13T10:36:36+1200
- **result**: other error (JsonSchemaValueException)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/bin/python`)

## trace

```
input at level 14 started
input at level 15 started
input at level 16 started
input at level 17 started
input at level 18 started
input at level 19 started
input at level 20 started
input at level 21 started
input at level 22 started
input at level 23 started
input at level 24 started
input at level 25 started
...
input at level 2 started
input at level 3 started
input at level 4 started
input at level 5 started
input at level 6 started
input at level 7 started
input at level 8 started
input at level 9 started
input at level 10 started
input at level 11 started
input at level 12 started
input at level 13 started
input at level 14 started
input at level 15 started
input at level 16 started
input at level 17 started
input at level 18 started
input at level 19 started
input at level 20 started
input at level 21 started
input at level 22 started
input at level 23 started
input at level 24 started
input at level 25 started
timeout reached
reached level 25
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/02-nested-anyof/pov/main.py", line 103, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/02-nested-anyof/pov/main.py", line 46, in consume
    fastjsonschema.compile(d["schema"])(d["instance"])
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^
  File "<string>", line 4, in validate
  File "<string>", line 20, in validate____defs_l1
fastjsonschema.exceptions.JsonSchemaValueException: data cannot be validated by any definition
--- other exception stacktrace ends here --- 
other error: JsonSchemaValueException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/02-nested-anyof/pov/main.py", line 103, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/02-nested-anyof/pov/main.py", line 46, in consume
    fastjsonschema.compile(d["schema"])(d["instance"])
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^
  File "<string>", line 4, in validate
  File "<string>", line 20, in validate____defs_l1
fastjsonschema.exceptions.JsonSchemaValueException: data cannot be validated by any definition
--- other exception stacktrace ends here --- 
other error: JsonSchemaValueException (first seen at level 1, consumption)
```
