# pypdf — 01-nested-array

- **pov**: `PDF/pypi/pypdf/instances/01-nested-array/pov`
- **timestamp**: 2026-10-19T08:12:59+1300
- **result**: stackoverflow
- **runner**: python (`/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/bin/python`)

## trace

```
input at level 19 is 761 bytes, generated in 0ms and consumed in 192ms
input at level 20 started
input at level 20 is 801 bytes, generated in 0ms and consumed in 192ms
input at level 21 started
input at level 21 is 841 bytes, generated in 0ms and consumed in 210ms
input at level 22 started
input at level 22 is 881 bytes, generated in 0ms and consumed in 221ms
input at level 23 started
input at level 23 is 921 bytes, generated in 0ms and consumed in 246ms
input at level 24 started
input at level 24 is 961 bytes, generated in 0ms and consumed in 234ms
input at level 25 started
...
	... (earlier stack frames truncated)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 271, in read_from_stream
    arr.append(read_object(stream, pdf, forced_encoding))
               ~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 1559, in read_object
    return ArrayObject.read_from_stream(stream, pdf, forced_encoding)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 271, in read_from_stream
    arr.append(read_object(stream, pdf, forced_encoding))
               ~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 1559, in read_object
    return ArrayObject.read_from_stream(stream, pdf, forced_encoding)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 271, in read_from_stream
    arr.append(read_object(stream, pdf, forced_encoding))
               ~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 1559, in read_object
    return ArrayObject.read_from_stream(stream, pdf, forced_encoding)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 271, in read_from_stream
    arr.append(read_object(stream, pdf, forced_encoding))
               ~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
  File "/Users/rasheesh/projects/ttt2.0/experiments/PDF/pypi/pypdf/.venv/lib/python3.13/site-packages/pypdf/generic/_data_structures.py", line 1559, in read_object
    return ArrayObject.read_from_stream(stream, pdf, forced_encoding)
           ~~~~~~~~~~~~~~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
RecursionError: maximum recursion depth exceeded
```
