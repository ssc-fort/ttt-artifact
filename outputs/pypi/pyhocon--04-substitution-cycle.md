# pyhocon — 04-substitution-cycle

- **pov**: `HOCON/pypi/pyhocon/instances/04-substitution-cycle/pov`
- **timestamp**: 2026-08-13T10:31:34+1200
- **result**: other error (ConfigSubstitutionException)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/bin/python`)

## trace

```
input at level 1004 started
input at level 1005 started
input at level 1006 started
input at level 1007 started
input at level 1008 started
input at level 1009 started
input at level 1010 started
input at level 1011 started
input at level 1012 started
input at level 1013 started
input at level 1014 started
input at level 1015 started
...
input at level 999 started
input at level 1000 started
input at level 1001 started
input at level 1002 started
input at level 1003 started
input at level 1004 started
input at level 1005 started
input at level 1006 started
input at level 1007 started
input at level 1008 started
input at level 1009 started
input at level 1010 started
input at level 1011 started
input at level 1012 started
input at level 1013 started
input at level 1014 started
input at level 1015 started
timeout reached
reached level 1015
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/instances/04-substitution-cycle/pov/main.py", line 90, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/instances/04-substitution-cycle/pov/main.py", line 33, in consume
    ConfigFactory.parse_string(data.decode("utf-8"))
    ~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 155, in parse_string
    return ConfigParser().parse(content, basedir, resolve, unresolved_value)
           ~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 425, in parse
    has_unresolved = cls.resolve_substitutions(config, allow_unresolved)
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 664, in resolve_substitutions
    raise ConfigSubstitutionException("Cannot resolve {variables}. Check for cycles.".format(
    ...<3 lines>...
            col=col(substitution.loc, substitution.instring)) for substitution in substitutions)))
pyhocon.exceptions.ConfigSubstitutionException: Cannot resolve ${a1}: (line: 1, col: 6), ${a0}: (line: 2, col: 6). Check for cycles.
--- other exception stacktrace ends here --- 
other error: ConfigSubstitutionException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/instances/04-substitution-cycle/pov/main.py", line 90, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/instances/04-substitution-cycle/pov/main.py", line 33, in consume
    ConfigFactory.parse_string(data.decode("utf-8"))
    ~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 155, in parse_string
    return ConfigParser().parse(content, basedir, resolve, unresolved_value)
           ~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 425, in parse
    has_unresolved = cls.resolve_substitutions(config, allow_unresolved)
  File "/Users/jens/Development/TTT2.0/experiments/HOCON/pypi/pyhocon/.venv/lib/python3.14/site-packages/pyhocon/config_parser.py", line 664, in resolve_substitutions
    raise ConfigSubstitutionException("Cannot resolve {variables}. Check for cycles.".format(
    ...<3 lines>...
            col=col(substitution.loc, substitution.instring)) for substitution in substitutions)))
pyhocon.exceptions.ConfigSubstitutionException: Cannot resolve ${a1}: (line: 1, col: 6), ${a0}: (line: 2, col: 6). Check for cycles.
--- other exception stacktrace ends here --- 
other error: ConfigSubstitutionException (first seen at level 1, consumption)
```
