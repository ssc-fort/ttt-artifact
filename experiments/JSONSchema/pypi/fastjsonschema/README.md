# experiments/JSONSchema/pypi/fastjsonschema — Python PoV pilot (fastjsonschema)

Python analog of the Java JSON Schema experiments (`experiments/JSONSchema/mvn/*`). Each instance is a
tiny self-contained project with a `pov/main.py` that ports the Java PoV's `generate`/`consume`
logic and escalating `main` — **no tests are ported**. Dependency: `fastjsonschema==2.21.1`.

```
requirements.txt   the (potentially vulnerable) target package
instances/
  01-recursive-ref/    recursive $ref            -> RecursionError
  02-nested-anyof/      nested anyOf ($ref doubling)  (bounded on this lib — discriminator)
  03-deep-nested/       deeply nested object      -> RecursionError (fastjsonschema: IndentationError)
  04-redos-pattern/     ^(a+)+$ catastrophic regex -> ReDoS -> timeout
```

## Run one PoV
```
cd experiments/JSONSchema/pypi/fastjsonschema
python3 -m venv .venv && . .venv/bin/activate && pip install -r requirements.txt
python3 instances/01-recursive-ref/pov/main.py
```
Or run the whole pilot from the repo root with `./run-all-povs.sh` (captures to `outputs/pypi/`).

The runner escalates the input depth and ends on a `RecursionError` / `MemoryError` (uncaught) or the
60-second watchdog (`timeout reached`); the per-level output matches the Java PoVs so the same
downstream capture/analysis applies.
