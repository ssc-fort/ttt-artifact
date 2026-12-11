# jinja2 — 01-nested-directives

- **pov**: `Templating/pypi/jinja2/instances/01-nested-directives/pov`
- **timestamp**: 2026-10-19T08:12:36+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/bin/python`)

## trace

```
input at level 239 is 5,020 bytes, generated in 1ms and consumed in 5,924ms
input at level 240 started
input at level 240 is 5,041 bytes, generated in 1ms and consumed in 5,945ms
input at level 241 started
input at level 241 is 5,062 bytes, generated in 1ms and consumed in 5,988ms
input at level 242 started
input at level 242 is 5,083 bytes, generated in 2ms and consumed in 6,087ms
input at level 243 started
input at level 243 is 5,104 bytes, generated in 1ms and consumed in 6,247ms
input at level 244 started
input at level 244 is 5,125 bytes, generated in 4ms and consumed in 6,026ms
input at level 245 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 558, in parse_not
    return self.parse_compare()
           ~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 562, in parse_compare
    expr = self.parse_math1()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 585, in parse_math1
    left = self.parse_concat()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 596, in parse_concat
    args = [self.parse_math2()]
            ~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 606, in parse_math2
    left = self.parse_pow()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 617, in parse_pow
    left = self.parse_unary()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 637, in parse_unary
    node = self.parse_primary()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 649, in parse_primary
    next(self.stream)
    ~~~~^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/lexer.py", line 391, in __next__
    self.current = next(self._iter)
                   ~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/lexer.py", line 667, in wrap
    yield Token(lineno, token, value)
          ~~~~~^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
