# ion-python — 01-nested-list

- **pov**: `Ion/pypi/ion-python/instances/01-nested-list/pov`
- **timestamp**: 2026-08-13T10:32:34+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/.venv/bin/python`)

## trace

```
input at level 6165 started
input at level 6166 started
input at level 6167 started
input at level 6168 started
input at level 6169 started
input at level 6170 started
input at level 6171 started
input at level 6172 started
input at level 6173 started
input at level 6174 started
input at level 6175 started
input at level 6176 started
...
timeout reached
reached level 6176
--- other exception stacktrace started here --- 
at input level 2905 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/instances/01-nested-list/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/instances/01-nested-list/pov/main.py", line 19, in consume
    simpleion.loads(data.decode())
    ~~~~~~~~~~~~~~~^^^^^^^^^^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/.venv/lib/python3.14/site-packages/amazon/ion/simpleion.py", line 288, in loads
    return load(ion_buffer, catalog=catalog, single_value=single_value,
                parse_eagerly=parse_eagerly, text_buffer_size_limit=text_buffer_size_limit, value_model=value_model)
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/.venv/lib/python3.14/site-packages/amazon/ion/simpleion.py", line 271, in load
    return load_extension(fp, parse_eagerly=parse_eagerly, single_value=single_value,
                          text_buffer_size_limit=text_buffer_size_limit, value_model=value_model)
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/.venv/lib/python3.14/site-packages/amazon/ion/simpleion.py", line 498, in load_extension
    value = next(iterator)
amazon.ion.exceptions.IonException: IERR_READ_ERROR 
--- other exception stacktrace ends here --- 
note: IonException first seen at level 2905 (consumption); earlier level(s) consumed cleanly
```
