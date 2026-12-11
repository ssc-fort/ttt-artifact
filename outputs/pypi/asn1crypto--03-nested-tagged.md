# asn1crypto — 03-nested-tagged

- **pov**: `ASN1/pypi/asn1crypto/instances/03-nested-tagged/pov`
- **timestamp**: 2026-08-13T10:21:19+1200
- **result**: other error (ValueError)
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/bin/python`)

## trace

```
input at level 22362 started
input at level 22363 started
input at level 22364 started
input at level 22365 started
input at level 22366 started
input at level 22367 started
input at level 22368 started
input at level 22369 started
input at level 22370 started
input at level 22371 started
input at level 22372 started
input at level 22373 started
...
input at level 22361 started
input at level 22362 started
input at level 22363 started
input at level 22364 started
input at level 22365 started
input at level 22366 started
input at level 22367 started
input at level 22368 started
input at level 22369 started
input at level 22370 started
input at level 22371 started
input at level 22372 started
input at level 22373 started
timeout reached
reached level 22373
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/03-nested-tagged/pov/main.py", line 98, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/03-nested-tagged/pov/main.py", line 41, in consume
    core.load(data).native
    ~~~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 166, in load
    return Asn1Value.load(encoded_data, strict=strict)
           ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 230, in load
    value, _ = _parse_build(encoded_data, spec=spec, spec_params=kwargs, strict=strict)
               ~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 5676, in _parse_build
    return (_build(*info, spec=spec, spec_params=spec_params), new_pointer)
            ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 5606, in _build
    raise ValueError(unwrap(
    ...<6 lines>...
    ))
ValueError: Unknown element - context class, constructed method, tag 0
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/03-nested-tagged/pov/main.py", line 98, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/instances/03-nested-tagged/pov/main.py", line 41, in consume
    core.load(data).native
    ~~~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 166, in load
    return Asn1Value.load(encoded_data, strict=strict)
           ~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 230, in load
    value, _ = _parse_build(encoded_data, spec=spec, spec_params=kwargs, strict=strict)
               ~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 5676, in _parse_build
    return (_build(*info, spec=spec, spec_params=spec_params), new_pointer)
            ~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/ASN1/pypi/asn1crypto/.venv/lib/python3.14/site-packages/asn1crypto/core.py", line 5606, in _build
    raise ValueError(unwrap(
    ...<6 lines>...
    ))
ValueError: Unknown element - context class, constructed method, tag 0
--- other exception stacktrace ends here --- 
other error: ValueError (first seen at level 1, consumption)
```
