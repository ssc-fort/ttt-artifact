# pyhocon — 01-nested-object

- **pov**: `HOCON/pypi/pyhocon/instances/01-nested-object/pov`
- **timestamp**: 2026-10-19T08:12:47+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/bin/python`)

## trace

```
input at level 27 is 109 bytes, generated in 0ms and consumed in 7,024ms
input at level 28 started
input at level 28 is 113 bytes, generated in 0ms and consumed in 8,678ms
input at level 29 started
input at level 29 is 117 bytes, generated in 0ms and consumed in 6,947ms
input at level 30 started
input at level 30 is 121 bytes, generated in 0ms and consumed in 9,056ms
input at level 31 started
input at level 31 is 125 bytes, generated in 0ms and consumed in 7,519ms
input at level 32 started
input at level 32 is 129 bytes, generated in 0ms and consumed in 7,628ms
input at level 33 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 5155, in parseImpl
    return self.expr._parse(instring, loc, do_actions, callPreParse=False)
           ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 956, in _parseNoCache
    loc, tokens = self.parseImpl(instring, pre_loc, do_actions)
                  ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 4874, in parseImpl
    return e._parse(instring, loc, do_actions)
           ~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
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
  File "/Users/rasheesh/projects/ttt2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.13/site-packages/pyparsing/core.py", line 4874, in parseImpl
    return e._parse(instring, loc, do_actions)
           ~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
