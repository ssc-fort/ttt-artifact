# jsonschema — 04-redos-pattern

- **pov**: `JSONSchema/pypi/jsonschema/instances/04-redos-pattern/pov`
- **timestamp**: 2026-08-13T10:40:01+1200
- **result**: other error (ValidationError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/bin/python`)

## trace

```
input at level 20 started
input at level 21 started
input at level 22 started
input at level 23 started
input at level 24 started
input at level 25 started
input at level 26 started
input at level 27 started
input at level 28 started
input at level 29 started
input at level 30 started
input at level 31 started
...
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
input at level 26 started
input at level 27 started
input at level 28 started
input at level 29 started
input at level 30 started
input at level 31 started
timeout reached
reached level 31
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/04-redos-pattern/pov/main.py", line 100, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/04-redos-pattern/pov/main.py", line 43, in consume
    jsonschema.validate(instance=d["instance"], schema=d["schema"])
    ~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.14/site-packages/jsonschema/validators.py", line 1332, in validate
    raise error
jsonschema.exceptions.ValidationError: 'ab' does not match '^(a+)+$'

Failed validating 'pattern' in schema:
    {'type': 'string', 'pattern': '^(a+)+$'}

On instance:
    'ab'
--- other exception stacktrace ends here --- 
other error: ValidationError (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/04-redos-pattern/pov/main.py", line 100, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/04-redos-pattern/pov/main.py", line 43, in consume
    jsonschema.validate(instance=d["instance"], schema=d["schema"])
    ~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.14/site-packages/jsonschema/validators.py", line 1332, in validate
    raise error
jsonschema.exceptions.ValidationError: 'ab' does not match '^(a+)+$'

Failed validating 'pattern' in schema:
    {'type': 'string', 'pattern': '^(a+)+$'}

On instance:
    'ab'
--- other exception stacktrace ends here --- 
other error: ValidationError (first seen at level 1, consumption)
```
