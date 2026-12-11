# fastjsonschema — 03-deep-nested

- **pov**: `JSONSchema/pypi/fastjsonschema/instances/03-deep-nested/pov`
- **timestamp**: 2026-10-19T08:12:40+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/bin/python`)

## trace

```
input at level 235 started
input at level 236 started
input at level 237 started
input at level 238 started
input at level 239 started
input at level 240 started
input at level 241 started
input at level 242 started
input at level 243 started
input at level 244 started
input at level 245 started
input at level 246 started
...
	... (earlier stack frames truncated)
    self.generate_func_code_block(
    ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~^
        prop_definition,
        ^^^^^^^^^^^^^^^^
    ...<2 lines>...
        clear_variables=True,
        ^^^^^^^^^^^^^^^^^^^^^
    )
    ^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/generator.py", line 167, in generate_func_code_block
    count = self._generate_func_code_block(definition)
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/draft06.py", line 44, in _generate_func_code_block
    return self.run_generate_functions(definition)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/generator.py", line 188, in run_generate_functions
    func()
    ~~~~^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/draft06.py", line 84, in generate_type
    self.exc('{name} must be {}', ' or '.join(types), rule='type')
    ~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/generator.py", line 295, in exc
    self.l(msg, *args, definition=repr(definition), rule=repr(rule), definition_rule=definition_rule)
    ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/indent.py", line 16, in wrapper
    return Indent(self, line)
RecursionError: maximum recursion depth exceeded
--- other exception stacktrace started here --- 
at input level 100 (consumption)
Traceback (most recent call last):
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/03-deep-nested/pov/main.py", line 104, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/instances/03-deep-nested/pov/main.py", line 47, in consume
    fastjsonschema.compile(d["schema"])(d["instance"])
    ~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/JSONSchema/pypi/fastjsonschema/.venv/lib/python3.13/site-packages/fastjsonschema/__init__.py", line 286, in compile
    exec(code_generator.func_code, global_state)
    ~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "<string>", line 5
    raise JsonSchemaValueException("" + (name_prefix or "data") + " must be object", value=data, name="" + (name_prefix or "data") + "", definition={'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'object', 'properties': {'p': {'type': 'string'}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}}, rule='type')
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ^
SyntaxError: too many nested parentheses
--- other exception stacktrace ends here --- 
```
