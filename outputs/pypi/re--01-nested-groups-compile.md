# re — 01-nested-groups-compile

- **pov**: `Regex/pypi/re/instances/01-nested-groups-compile/pov`
- **timestamp**: 2026-10-19T08:14:13+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/Regex/pypi/re/.venv/bin/python`)

## trace

```
input at level 489 is 979 bytes, generated in 0ms and consumed in 1,665ms
input at level 490 started
input at level 490 is 981 bytes, generated in 2ms and consumed in 1,668ms
input at level 491 started
input at level 491 is 983 bytes, generated in 1ms and consumed in 1,680ms
input at level 492 started
input at level 492 is 985 bytes, generated in 1ms and consumed in 1,680ms
input at level 493 started
input at level 493 is 987 bytes, generated in 1ms and consumed in 1,668ms
input at level 494 started
input at level 494 is 989 bytes, generated in 1ms and consumed in 1,671ms
input at level 495 started
...
	... (earlier stack frames truncated)
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 459, in _parse_sub
    itemsappend(_parse(source, state, verbose, nested + 1,
                ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
                       not nested and not items))
                       ^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 863, in _parse
    p = _parse_sub(source, state, sub_verbose, nested + 1)
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 459, in _parse_sub
    itemsappend(_parse(source, state, verbose, nested + 1,
                ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
                       not nested and not items))
                       ^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 863, in _parse
    p = _parse_sub(source, state, sub_verbose, nested + 1)
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 459, in _parse_sub
    itemsappend(_parse(source, state, verbose, nested + 1,
                ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
                       not nested and not items))
                       ^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 529, in _parse
    sourceget()
    ~~~~~~~~~^^
  File "/Library/Frameworks/Python.framework/Versions/3.13/lib/python3.13/re/_parser.py", line 262, in get
    self.__next()
    ~~~~~~~~~~~^^
RecursionError: maximum recursion depth exceeded
```
