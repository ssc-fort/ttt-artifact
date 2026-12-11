# jsonschema — 02-nested-anyof

- **pov**: `JSONSchema/pypi/jsonschema/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-13T10:38:58+1200
- **result**: other error (ValidationError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/bin/python`)

## trace

```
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
...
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
timeout reached
reached level 20
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/02-nested-anyof/pov/main.py", line 103, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/02-nested-anyof/pov/main.py", line 46, in consume
    jsonschema.validate(instance=d["instance"], schema=d["schema"])
    ~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.14/site-packages/jsonschema/validators.py", line 1332, in validate
    raise error
jsonschema.exceptions.ValidationError: 'x' is not valid under any of the given schemas

Failed validating 'anyOf' in schema:
    {'anyOf': [{'$ref': '#/$defs/l0'}, {'$ref': '#/$defs/l0'}]}

On instance:
    'x'
--- other exception stacktrace ends here --- 
other error: ValidationError (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/02-nested-anyof/pov/main.py", line 103, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/instances/02-nested-anyof/pov/main.py", line 46, in consume
    jsonschema.validate(instance=d["instance"], schema=d["schema"])
    ~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.14/site-packages/jsonschema/validators.py", line 1332, in validate
    raise error
jsonschema.exceptions.ValidationError: 'x' is not valid under any of the given schemas

Failed validating 'anyOf' in schema:
    {'anyOf': [{'$ref': '#/$defs/l0'}, {'$ref': '#/$defs/l0'}]}

On instance:
    'x'
--- other exception stacktrace ends here --- 
other error: ValidationError (first seen at level 1, consumption)
```
