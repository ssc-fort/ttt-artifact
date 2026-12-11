# svgelements — 02-nested-svg

- **pov**: `SVG/pypi/svgelements/instances/02-nested-svg/pov`
- **timestamp**: 2026-10-19T08:14:15+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/bin/python`)

## trace

```
input at level 44 is 9,733 bytes, generated in 2ms and consumed in 28,866ms
input at level 45 started
input at level 45 is 9,953 bytes, generated in 3ms and consumed in 29,330ms
input at level 46 started
input at level 46 is 10,173 bytes, generated in 2ms and consumed in 30,666ms
input at level 47 started
input at level 47 is 10,393 bytes, generated in 4ms and consumed in 32,121ms
input at level 48 started
input at level 48 is 10,613 bytes, generated in 3ms and consumed in 33,099ms
input at level 49 started
input at level 49 is 10,833 bytes, generated in 2ms and consumed in 35,573ms
input at level 50 started
...
	... (earlier stack frames truncated)
Traceback (most recent call last):
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/02-nested-svg/pov/main.py", line 98, in <module>
    main()
    ~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/02-nested-svg/pov/main.py", line 77, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/02-nested-svg/pov/main.py", line 20, in consume
    svgelements.SVG.parse(io.BytesIO(data))
    ~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/lib/python3.13/site-packages/svgelements/svgelements.py", line 9034, in parse
    for tag, event, elem in SVG._use_structure_parse(source):
                            ~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/lib/python3.13/site-packages/svgelements/svgelements.py", line 8988, in _use_structure_parse
    yield from semiparse(nodes)
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/lib/python3.13/site-packages/svgelements/svgelements.py", line 8973, in semiparse
    yield from semiparse(children)
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/lib/python3.13/site-packages/svgelements/svgelements.py", line 8973, in semiparse
    yield from semiparse(children)
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/lib/python3.13/site-packages/svgelements/svgelements.py", line 8973, in semiparse
    yield from semiparse(children)
  [Previous line repeated 992 more times]
RecursionError: maximum recursion depth exceeded
```
