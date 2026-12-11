# ion-python — 03-nested-sexp

- **pov**: `Ion/pypi/ion-python/instances/03-nested-sexp/pov`
- **timestamp**: 2026-08-13T10:34:35+1200
- **result**: timeout
- **runner**: python (`/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/.venv/bin/python`)

## trace

```
input at level 6050 started
input at level 6051 started
input at level 6052 started
input at level 6053 started
input at level 6054 started
input at level 6055 started
input at level 6056 started
input at level 6057 started
input at level 6058 started
input at level 6059 started
input at level 6060 started
input at level 6061 started
...
timeout reached
reached level 6061
--- other exception stacktrace started here --- 
at input level 2905 (consumption)
Traceback (most recent call last):
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/instances/03-nested-sexp/pov/main.py", line 76, in main
    consume(data); t2 = time.perf_counter_ns()
    ~~~~~~~^^^^^^
  File "/Users/jens/Development/TTT2.0/experiments/Ion/pypi/ion-python/instances/03-nested-sexp/pov/main.py", line 19, in consume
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
