# jinja2 — 02-nested-interpolation

- **pov**: `Templating/pypi/jinja2/instances/02-nested-interpolation/pov`
- **timestamp**: 2026-10-19T08:12:37+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/bin/python`)

## trace

```
input at level 29 is 123 bytes, generated in 0ms and consumed in 456ms
input at level 30 started
input at level 30 is 127 bytes, generated in 0ms and consumed in 472ms
input at level 31 started
input at level 31 is 131 bytes, generated in 0ms and consumed in 486ms
input at level 32 started
input at level 32 is 135 bytes, generated in 0ms and consumed in 500ms
input at level 33 started
input at level 33 is 139 bytes, generated in 0ms and consumed in 521ms
input at level 34 started
input at level 34 is 143 bytes, generated in 0ms and consumed in 535ms
input at level 35 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 518, in parse_expression
    return self.parse_condexpr()
           ~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 523, in parse_condexpr
    expr1 = self.parse_or()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 538, in parse_or
    left = self.parse_and()
  File "/Users/rasheesh/projects/ttt2.0/experiments/Templating/pypi/jinja2/.venv/lib/python3.13/site-packages/jinja2/parser.py", line 547, in parse_and
    left = self.parse_not()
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
RecursionError: maximum recursion depth exceeded
```
