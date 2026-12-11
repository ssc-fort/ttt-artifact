# pyyaml — 01-nested-sequence

- **pov**: `YAML/pypi/pyyaml/instances/01-nested-sequence/pov`
- **timestamp**: 2026-10-19T08:14:00+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/bin/python`)

## trace

```
input at level 488 is 976 bytes, generated in 0ms and consumed in 46,186ms
input at level 489 started
input at level 489 is 978 bytes, generated in 0ms and consumed in 46,155ms
input at level 490 started
input at level 490 is 980 bytes, generated in 0ms and consumed in 46,419ms
input at level 491 started
input at level 491 is 982 bytes, generated in 0ms and consumed in 46,121ms
input at level 492 started
input at level 492 is 984 bytes, generated in 0ms and consumed in 46,171ms
input at level 493 started
input at level 493 is 986 bytes, generated in 0ms and consumed in 46,676ms
input at level 494 started
...
	... (earlier stack frames truncated)
    node.value.append(self.compose_node(node, index))
                      ~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/composer.py", line 82, in compose_node
    node = self.compose_sequence_node(anchor)
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/composer.py", line 110, in compose_sequence_node
    while not self.check_event(SequenceEndEvent):
              ~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 98, in check_event
    self.current_event = self.state()
                         ~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 474, in parse_flow_sequence_first_entry
    return self.parse_flow_sequence_entry(first=True)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 495, in parse_flow_sequence_entry
    return self.parse_flow_node()
           ~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 268, in parse_flow_node
    return self.parse_node()
           ~~~~~~~~~~~~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/parser.py", line 274, in parse_node
    if self.check_token(AliasToken):
       ~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/YAML/pypi/pyyaml/.venv/lib/python3.13/site-packages/yaml/scanner.py", line 115, in check_token
    while self.need_more_tokens():
          ~~~~~~~~~~~~~~~~~~~~~^^
RecursionError: maximum recursion depth exceeded
```
