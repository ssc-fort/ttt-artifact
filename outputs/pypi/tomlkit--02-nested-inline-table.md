# tomlkit — 02-nested-inline-table

- **pov**: `TOML/pypi/tomlkit/instances/02-nested-inline-table/pov`
- **timestamp**: 2026-08-13T10:57:24+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/bin/python`)

## trace

```
input at level 147481 started
input at level 147482 started
input at level 147483 started
input at level 147484 started
input at level 147485 started
input at level 147486 started
input at level 147487 started
input at level 147488 started
input at level 147489 started
input at level 147490 started
input at level 147491 started
input at level 147492 started
...
timeout reached
reached level 147491
--- other exception stacktrace started here --- 
at input level 101 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/instances/02-nested-inline-table/pov/main.py", line 77, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/instances/02-nested-inline-table/pov/main.py", line 20, in consume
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
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 499, in _parse_value
    return self._parse_nested(self._parse_inline_table)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 629, in _parse_nested
    return parse()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 729, in _parse_inline_table
    key, val = self._parse_key_value(False)
               ~~~~~~~~~~~~~~~~~~~~~^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 390, in _parse_key_value
    val = self._parse_value()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 499, in _parse_value
    return self._parse_nested(self._parse_inline_table)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 629, in _parse_nested
    return parse()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 729, in _parse_inline_table
    key, val = self._parse_key_value(False)
               ~~~~~~~~~~~~~~~~~~~~~^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 390, in _parse_key_value
    val = self._parse_value()
  File "/Users/jens/Development/TTT2.0/experiments/TOML/pypi/tomlkit/.venv/lib/python3.14/site-packages/tomlkit/parser.py", line 499, in _parse_value
    return self._parse_nested(self._parse_inline_table)
           ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^
	... (985 more line(s))
--- other exception stacktrace ends here --- 
note: ParseError first seen at level 101 (consumption); earlier level(s) consumed cleanly
```
