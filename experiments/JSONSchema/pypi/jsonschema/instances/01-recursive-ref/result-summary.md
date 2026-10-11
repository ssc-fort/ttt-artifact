# 01 — recursive-ref  (Python pilot)

> **Pilot PoV** — Python port of the Java `experiments/JSONSchema/mvn/*/instances/01-recursive-ref` input
> generator. Only the `generate`/`consume` logic and the escalating `main` are ported (no tests).
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`), or use `run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
Predicted/observed: **RecursionError** (Python's stack-limit analog of StackOverflow). A self-referential `$ref` schema validated against a matching nested instance recurses per level (jsonschema ~depth 200; fastjsonschema ~depth 1200 in the sandbox smoke test).

## 2. The instance
- **Amplifier:** recursive $ref (self-referential node) -> validator recursion.
- **Trigger:** python-jsonschema (`consume` validates `instance` against `schema`).

## 3. The generated input `g(n)`
Same JSON generator as the Java PoV. Sample inputs committed under `input/` (depths 1..10, `.json`).

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached` (watchdog), or an uncaught `RecursionError`/`MemoryError` traceback —
recognised by `run-all-povs.sh` as stackoverflow / out-of-memory respectively.

## 5. PoV project structure (this folder)
```
pov/main.py        generate(depth) + consume(data) + escalating runner (RecursionError/MemoryError/timeout)
input/             committed sample inputs (JSON)
```
