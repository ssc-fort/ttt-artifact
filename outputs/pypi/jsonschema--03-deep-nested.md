# jsonschema — 03-deep-nested

- **pov**: `JSONSchema/pypi/jsonschema/instances/03-deep-nested/pov`
- **timestamp**: 2026-10-19T08:12:46+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/bin/python`)

## trace

```
input at level 92 is 3,999 bytes, generated in 24ms and consumed in 14,037ms
input at level 93 started
input at level 93 is 4,042 bytes, generated in 23ms and consumed in 14,205ms
input at level 94 started
input at level 94 is 4,085 bytes, generated in 25ms and consumed in 14,378ms
input at level 95 started
input at level 95 is 4,128 bytes, generated in 25ms and consumed in 14,660ms
input at level 96 started
input at level 96 is 4,171 bytes, generated in 25ms and consumed in 14,805ms
input at level 97 started
input at level 97 is 4,214 bytes, generated in 25ms and consumed in 14,980ms
input at level 98 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/_keywords.py", line 296, in properties
    yield from validator.descend(
    ...<4 lines>...
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/validators.py", line 431, in descend
    for error in errors:
                 ^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/_keywords.py", line 340, in anyOf
    errs = list(validator.descend(instance, subschema, schema_path=index))
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/validators.py", line 431, in descend
    for error in errors:
                 ^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/_keywords.py", line 275, in ref
    yield from validator._validate_reference(ref=ref, instance=instance)
               ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/validators.py", line 462, in _validate_reference
    resolved = self._resolver.lookup(ref)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/referencing/_core.py", line 689, in lookup
    resolver = self._evolve(registry=retrieved.registry, base_uri=uri)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/referencing/_core.py", line 723, in _evolve
    return evolve(self, base_uri=base_uri, previous=previous, **kwargs)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/attr/_make.py", line 633, in evolve
    attrs = fields(cls)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/attr/_make.py", line 1915, in fields
    generic_base = get_generic_base(cls)
RecursionError: maximum recursion depth exceeded
```
