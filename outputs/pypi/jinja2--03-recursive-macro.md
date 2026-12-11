# jinja2 — 03-recursive-macro

- **pov**: `Templating/pypi/jinja2/instances/03-recursive-macro/pov`
- **timestamp**: 2026-10-19T08:12:38+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/bin/python`)

## trace

```
input at level 242 is 77 bytes, generated in 0ms and consumed in 818ms
input at level 243 started
input at level 243 is 77 bytes, generated in 0ms and consumed in 816ms
input at level 244 started
input at level 244 is 77 bytes, generated in 0ms and consumed in 821ms
input at level 245 started
input at level 245 is 77 bytes, generated in 0ms and consumed in 822ms
input at level 246 started
input at level 246 is 77 bytes, generated in 0ms and consumed in 827ms
input at level 247 started
input at level 247 is 77 bytes, generated in 0ms and consumed in 823ms
input at level 248 started
...
	... (earlier stack frames truncated)
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
  File "<template>", line 1, in template
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/runtime.py", line 784, in _invoke
    rv = self._func(*arguments)
RecursionError: maximum recursion depth exceeded
```
