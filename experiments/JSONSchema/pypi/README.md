# experiments/JSONSchema/py — Python PoV pilot

A pilot that ports the Java JSON Schema PoVs (`experiments/JSONSchema/mvn/*`) to Python, to look for
the same classes of algorithmic-complexity DoS in popular Python JSON Schema packages. It deliberately
does **not** port the TTT static analysis or the JUnit tests — only the input generators (`generate`)
and the trigger (`consume`), wrapped in the same escalating `main` used by the Java PoVs.

Packages covered (start set):
- `jsonschema`     — the de-facto standard validator (python-jsonschema)
- `fastjsonschema` — a schema-to-Python-code compiler

Each `instances/<id>/pov/main.py` prints the same per-level line as the Java PoVs
(`input at level N is M bytes, generated in Xms and consumed in Yms`) and ends the same three ways:
`timeout reached`, or an uncaught `RecursionError` (≈ StackOverflowError) / `MemoryError`
(≈ OutOfMemoryError). Run everything with `../../../run-all-povs.sh`, which captures each run to
`outputs/pypi/<package>--<instance>.md` in the same format as the Maven runner.

**Sandbox smoke test (jsonschema 3.2.0 / fastjsonschema 2.22.1):** recursive-ref & deep-nested ->
RecursionError; redos-pattern -> catastrophic backtracking (~3.8s at depth 28, i.e. it will hit the
watchdog as depth grows); nested-anyof -> bounded (fast reject). Confirm on the pinned versions.
