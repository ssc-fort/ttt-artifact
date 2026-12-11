# pyyaml — 02-nested-mapping

- **pov**: `YAML/pypi/pyyaml/instances/02-nested-mapping/pov`
- **timestamp**: 2026-10-19T08:14:09+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/bin/python`)

## trace

```
input at level 486 is 2,431 bytes, generated in 1ms and consumed in 12,857ms
input at level 487 started
input at level 487 is 2,436 bytes, generated in 1ms and consumed in 13,797ms
input at level 488 started
input at level 488 is 2,441 bytes, generated in 1ms and consumed in 12,922ms
input at level 489 started
input at level 489 is 2,446 bytes, generated in 1ms and consumed in 12,934ms
input at level 490 started
input at level 490 is 2,451 bytes, generated in 1ms and consumed in 12,973ms
input at level 491 started
input at level 491 is 2,456 bytes, generated in 1ms and consumed in 12,986ms
input at level 492 started
...
	... (earlier stack frames truncated)
              ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 98, in check_event
    self.current_event = self.state()
                         ~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 540, in parse_flow_mapping_first_key
    return self.parse_flow_mapping_key(first=True)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 543, in parse_flow_mapping_key
    if not self.check_token(FlowMappingEndToken):
           ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/scanner.py", line 116, in check_token
    self.fetch_more_tokens()
    ~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/scanner.py", line 255, in fetch_more_tokens
    return self.fetch_plain()
           ~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/scanner.py", line 671, in fetch_plain
    self.save_possible_simple_key()
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/scanner.py", line 309, in save_possible_simple_key
    self.index, self.line, self.column, self.get_mark())
                                        ~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/reader.py", line 116, in get_mark
    return Mark(self.name, self.index, self.line, self.column,
            self.buffer, self.pointer)
RecursionError: maximum recursion depth exceeded
```
