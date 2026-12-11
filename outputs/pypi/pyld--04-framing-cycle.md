# pyld — 04-framing-cycle

- **pov**: `json-ld/pypi/pyld/instances/04-framing-cycle/pov`
- **timestamp**: 2026-10-19T08:12:52+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/bin/python`)

## trace

```
input at level 490 is 27,785 bytes, generated in 95ms and consumed in 24,350ms
input at level 491 started
input at level 491 is 27,842 bytes, generated in 95ms and consumed in 24,323ms
input at level 492 started
input at level 492 is 27,899 bytes, generated in 97ms and consumed in 24,439ms
input at level 493 started
input at level 493 is 27,956 bytes, generated in 95ms and consumed in 24,751ms
input at level 494 started
input at level 494 is 28,013 bytes, generated in 97ms and consumed in 24,549ms
input at level 495 started
input at level 495 is 28,070 bytes, generated in 95ms and consumed in 24,851ms
input at level 496 started
...
	... (earlier stack frames truncated)
    input_[prop] = self._cleanup_preserve(v, options)
                   ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 4999, in _cleanup_preserve
    result = self._cleanup_preserve(e, options)
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5042, in _cleanup_preserve
    input_[prop] = self._cleanup_preserve(v, options)
                   ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 4999, in _cleanup_preserve
    result = self._cleanup_preserve(e, options)
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5042, in _cleanup_preserve
    input_[prop] = self._cleanup_preserve(v, options)
                   ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 4999, in _cleanup_preserve
    result = self._cleanup_preserve(e, options)
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5042, in _cleanup_preserve
    input_[prop] = self._cleanup_preserve(v, options)
                   ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 4999, in _cleanup_preserve
    result = self._cleanup_preserve(e, options)
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 5013, in _cleanup_preserve
    if _is_value(input_):
       ~~~~~~~~~^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/json-ld/pypi/pyld/.venv/lib/python3.13/site-packages/pyld/jsonld.py", line 6458, in _is_value
    return _is_object(v) and '@value' in v
           ~~~~~~~~~~^^^
RecursionError: maximum recursion depth exceeded
```
