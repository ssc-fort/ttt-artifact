# pyld — 01-nested-node-expansion

- **pov**: `json-ld/pypi/pyld/instances/01-nested-node-expansion/pov`
- **timestamp**: 2026-10-19T08:12:49+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/bin/python`)

## trace

```
	... (earlier stack frames truncated)
        term_ctx, key, value, options, inside_list=False
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 2166, in _expand
    self._expand_object(
    ~~~~~~~~~~~~~~~~~~~^
        active_ctx,
        ^^^^^^^^^^^
    ...<7 lines>...
        type_scoped_ctx,
        ^^^^^^^^^^^^^^^^
    )
    ^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 2688, in _expand_object
    expanded_value = self._expand(
        term_ctx, key, value, options, inside_list=False
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 2107, in _expand
    or self._expand_iri(active_ctx, active_property, vocab=True) == '@graph'
       ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6057, in _expand_iri
    if value is None or _is_keyword(value) or not _is_string(value):
                        ~~~~~~~~~~~^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6282, in _is_keyword
    if not _is_string(v):
           ~~~~~~~~~~^^^
RecursionError: maximum recursion depth exceeded
```
