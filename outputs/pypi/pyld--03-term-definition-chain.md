# pyld — 03-term-definition-chain

- **pov**: `json-ld/pypi/pyld/instances/03-term-definition-chain/pov`
- **timestamp**: 2026-10-19T08:12:51+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/bin/python`)

## trace

```
input at level 489 is 7,166 bytes, generated in 75ms and consumed in 2,744ms
input at level 490 started
input at level 490 is 7,181 bytes, generated in 71ms and consumed in 2,788ms
input at level 491 started
input at level 491 is 7,196 bytes, generated in 72ms and consumed in 2,824ms
input at level 492 started
input at level 492 is 7,211 bytes, generated in 74ms and consumed in 2,786ms
input at level 493 started
input at level 493 is 7,226 bytes, generated in 74ms and consumed in 2,815ms
input at level 494 started
input at level 494 is 7,241 bytes, generated in 71ms and consumed in 2,776ms
input at level 495 started
...
	... (earlier stack frames truncated)
        active_ctx, id_, vocab=True, local_ctx=local_ctx, defined=defined
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6089, in _expand_iri
    self._create_term_definition(active_ctx, local_ctx, prefix, defined, {})
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5714, in _create_term_definition
    id_ = self._expand_iri(
        active_ctx, id_, vocab=True, local_ctx=local_ctx, defined=defined
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6089, in _expand_iri
    self._create_term_definition(active_ctx, local_ctx, prefix, defined, {})
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5714, in _create_term_definition
    id_ = self._expand_iri(
        active_ctx, id_, vocab=True, local_ctx=local_ctx, defined=defined
    )
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6089, in _expand_iri
    self._create_term_definition(active_ctx, local_ctx, prefix, defined, {})
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5563, in _create_term_definition
    elif _is_keyword(term):
         ~~~~~~~~~~~^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6282, in _is_keyword
    if not _is_string(v):
           ~~~~~~~~~~^^^
RecursionError: maximum recursion depth exceeded
```
