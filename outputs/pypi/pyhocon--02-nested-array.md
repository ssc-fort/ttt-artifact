# pyhocon — 02-nested-array

- **pov**: `HOCON/pypi/pyhocon/instances/02-nested-array/pov`
- **timestamp**: 2026-10-19T08:12:48+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/bin/python`)

## trace

```
input at level 56 is 113 bytes, generated in 0ms and consumed in 8,251ms
input at level 57 started
input at level 57 is 115 bytes, generated in 0ms and consumed in 12,121ms
input at level 58 started
input at level 58 is 117 bytes, generated in 1ms and consumed in 6,206ms
input at level 59 started
input at level 59 is 119 bytes, generated in 1ms and consumed in 6,431ms
input at level 60 started
input at level 60 is 121 bytes, generated in 0ms and consumed in 8,159ms
input at level 61 started
input at level 61 is 123 bytes, generated in 0ms and consumed in 6,529ms
input at level 62 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 956, in _parseNoCache
    loc, tokens = self.parseImpl(instring, pre_loc, do_actions)
                  ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 4612, in parseImpl
    loc, resultlist = self.exprs[0]._parse(
                      ~~~~~~~~~~~~~~~~~~~~^
        instring, loc, do_actions, callPreParse=False
        ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
    )
    ^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 956, in _parseNoCache
    loc, tokens = self.parseImpl(instring, pre_loc, do_actions)
                  ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 5155, in parseImpl
    return self.expr._parse(instring, loc, do_actions, callPreParse=False)
           ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 956, in _parseNoCache
    loc, tokens = self.parseImpl(instring, pre_loc, do_actions)
                  ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 5804, in parseImpl
    return super().parseImpl(instring, loc, do_actions)
           ~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 5683, in parseImpl
    loc, tokens = self_expr_parse(instring, loc, do_actions)
                  ~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
