# svgelements — 01-nested-groups

- **pov**: `SVG/pypi/svgelements/instances/01-nested-groups/pov`
- **timestamp**: 2026-10-19T08:14:14+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/.venv/bin/python`)

## trace

```
input at level 44 is 6,213 bytes, generated in 1ms and consumed in 21,400ms
input at level 45 started
input at level 45 is 6,353 bytes, generated in 3ms and consumed in 22,340ms
input at level 46 started
input at level 46 is 6,493 bytes, generated in 1ms and consumed in 23,433ms
input at level 47 started
input at level 47 is 6,633 bytes, generated in 2ms and consumed in 23,517ms
input at level 48 started
input at level 48 is 6,773 bytes, generated in 1ms and consumed in 24,544ms
input at level 49 started
input at level 49 is 6,913 bytes, generated in 1ms and consumed in 25,697ms
input at level 50 started
...
	... (earlier stack frames truncated)
Traceback (most recent call last):
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/01-nested-groups/pov/main.py", line 98, in <module>
    main()
    ~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/01-nested-groups/pov/main.py", line 77, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/SVG/pypi/svgelements/instances/01-nested-groups/pov/main.py", line 20, in consume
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
