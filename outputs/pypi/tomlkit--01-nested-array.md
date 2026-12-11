# tomlkit — 01-nested-array

- **pov**: `TOML/pypi/tomlkit/instances/01-nested-array/pov`
- **timestamp**: 2026-08-13T10:56:24+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/bin/python`)

## trace

```
input at level 253591 started
input at level 253592 started
input at level 253593 started
input at level 253594 started
input at level 253595 started
input at level 253596 started
input at level 253597 started
input at level 253598 started
input at level 253599 started
input at level 253600 started
input at level 253601 started
input at level 253602 started
...
timeout reached
reached level 253602
--- other exception stacktrace started here --- 
at input level 101 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/instances/01-nested-array/pov/main.py", line 77, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/instances/01-nested-array/pov/main.py", line 20, in consume
    tomlkit.parse(data.decode("utf-8"))
    ~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/api.py", line 106, in parse
    return Parser(string).parse()
           ~~~~~~~~~~~~~~~~~~~~^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 185, in parse
    item = self._parse_item()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 290, in _parse_item
    return self._parse_key_value(True)
           ~~~~~~~~~~~~~~~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 390, in _parse_key_value
    val = self._parse_value()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 497, in _parse_value
    return self._parse_nested(self._parse_array)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 629, in _parse_nested
    return parse()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 668, in _parse_array
    elems.append(self._parse_value())
                 ~~~~~~~~~~~~~~~~~^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 497, in _parse_value
    return self._parse_nested(self._parse_array)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 629, in _parse_nested
    return parse()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 668, in _parse_array
    elems.append(self._parse_value())
                 ~~~~~~~~~~~~~~~~~^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 497, in _parse_value
    return self._parse_nested(self._parse_array)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 629, in _parse_nested
    return parse()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 668, in _parse_array
    elems.append(self._parse_value())
	... (785 more line(s))
--- other exception stacktrace ends here --- 
note: ParseError first seen at level 101 (consumption); earlier level(s) consumed cleanly
```
