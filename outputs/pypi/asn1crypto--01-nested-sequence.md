# asn1crypto — 01-nested-sequence

- **pov**: `ASN1/pypi/asn1crypto/instances/01-nested-sequence/pov`
- **timestamp**: 2026-10-19T08:12:01+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/bin/python`)

## trace

```
input at level 988 is 3,785 bytes, generated in 377ms and consumed in 62,334ms
input at level 989 started
input at level 989 is 3,789 bytes, generated in 389ms and consumed in 59,166ms
input at level 990 started
input at level 990 is 3,793 bytes, generated in 395ms and consumed in 59,331ms
input at level 991 started
input at level 991 is 3,797 bytes, generated in 381ms and consumed in 60,724ms
input at level 992 started
input at level 992 is 3,801 bytes, generated in 383ms and consumed in 60,390ms
input at level 993 started
input at level 993 is 3,805 bytes, generated in 386ms and consumed in 59,425ms
input at level 994 started
...
	... (earlier stack frames truncated)
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/instances/01-nested-sequence/pov/main.py", line 41, in consume
    core.load(data).native
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 4044, in native
    self._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 3962, in _parse_children
    child._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 3962, in _parse_children
    child._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 3962, in _parse_children
    child._parse_children(recurse=True)
    ~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^
  [Previous line repeated 989 more times]
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 3960, in _parse_children
    child = _build(*child)
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 5617, in _build
    value = spec(contents=contents, class_=class_)
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 3379, in __init__
    Asn1Value.__init__(self, **kwargs)
    ~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.13/site-packages/asn1crypto/core.py", line 429, in __init__
    self.contents = contents
    ^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
