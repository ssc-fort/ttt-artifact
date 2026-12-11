# jsonschema — 01-recursive-ref

- **pov**: `JSONSchema/pypi/jsonschema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-10-19T08:12:39+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/bin/python`)

## trace

```
input at level 241 is 2,298 bytes, generated in 32ms and consumed in 2,488ms
input at level 242 started
input at level 242 is 2,307 bytes, generated in 32ms and consumed in 2,489ms
input at level 243 started
input at level 243 is 2,316 bytes, generated in 33ms and consumed in 2,521ms
input at level 244 started
input at level 244 is 2,325 bytes, generated in 33ms and consumed in 2,500ms
input at level 245 started
input at level 245 is 2,334 bytes, generated in 33ms and consumed in 2,503ms
input at level 246 started
input at level 246 is 2,343 bytes, generated in 33ms and consumed in 2,519ms
input at level 247 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/_keywords.py", line 275, in ref
    yield from validator._validate_reference(ref=ref, instance=instance)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/validators.py", line 431, in descend
    for error in errors:
                 ^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/jsonschema/.venv/lib/python3.13/site-packages/jsonschema/_keywords.py", line 296, in properties
    yield from validator.descend(
    ...<4 lines>...
    )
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
