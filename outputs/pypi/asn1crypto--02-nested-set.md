# asn1crypto — 02-nested-set

- **pov**: `ASN1/pypi/asn1crypto/instances/02-nested-set/pov`
- **timestamp**: 2026-08-13T10:20:19+1200
- **result**: other error (ValueError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/bin/python`)

## trace

```
input at level 21984 started
input at level 21985 started
input at level 21986 started
input at level 21987 started
input at level 21988 started
input at level 21989 started
input at level 21990 started
input at level 21991 started
input at level 21992 started
input at level 21993 started
input at level 21994 started
input at level 21995 started
...
input at level 21979 started
input at level 21980 started
input at level 21981 started
input at level 21982 started
input at level 21983 started
input at level 21984 started
input at level 21985 started
input at level 21986 started
input at level 21987 started
input at level 21988 started
input at level 21989 started
input at level 21990 started
input at level 21991 started
input at level 21992 started
input at level 21993 started
input at level 21994 started
input at level 21995 started
timeout reached
reached level 21995
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/02-nested-set/pov/main.py", line 98, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/02-nested-set/pov/main.py", line 41, in consume
    core.load(data).native
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4044, in native
    self._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4744, in _parse_children
    raise e
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4673, in _parse_children
    raise ValueError(unwrap(
    ...<8 lines>...
    ))
ValueError: Data for field 0 (universal class, primitive method, tag 5) does not match any of the field definitions
    while parsing asn1crypto.core.Set
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/02-nested-set/pov/main.py", line 98, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/02-nested-set/pov/main.py", line 41, in consume
    core.load(data).native
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4044, in native
    self._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4744, in _parse_children
    raise e
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 4673, in _parse_children
    raise ValueError(unwrap(
    ...<8 lines>...
    ))
ValueError: Data for field 0 (universal class, primitive method, tag 5) does not match any of the field definitions
    while parsing asn1crypto.core.Set
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
```
