# fastjsonschema — 01-recursive-ref

- **pov**: `JSONSchema/pypi/fastjsonschema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-10-19T08:12:39+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/bin/python`)

## trace

```
input at level 990 is 9,039 bytes, generated in 226ms and consumed in 653ms
input at level 991 started
input at level 991 is 9,048 bytes, generated in 223ms and consumed in 630ms
input at level 992 started
input at level 992 is 9,057 bytes, generated in 241ms and consumed in 669ms
input at level 993 started
input at level 993 is 9,066 bytes, generated in 225ms and consumed in 602ms
input at level 994 started
input at level 994 is 9,075 bytes, generated in 228ms and consumed in 656ms
input at level 995 started
input at level 995 is 9,084 bytes, generated in 225ms and consumed in 596ms
input at level 996 started
...
	... (earlier stack frames truncated)
Traceback (most recent call last):
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/01-recursive-ref/pov/main.py", line 124, in <module>
    main()
    ~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/01-recursive-ref/pov/main.py", line 103, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/01-recursive-ref/pov/main.py", line 46, in consume
    fastjsonschema.compile(d["schema"])(d["instance"])
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^
  File "<string>", line 4, in validate
  File "<string>", line 16, in validate____defs_node
  File "<string>", line 16, in validate____defs_node
  File "<string>", line 16, in validate____defs_node
  [Previous line repeated 993 more times]
RecursionError: maximum recursion depth exceeded
```
