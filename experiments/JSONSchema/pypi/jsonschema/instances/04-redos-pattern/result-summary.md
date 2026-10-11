# 04 — redos-pattern  (Python pilot)

> **Pilot PoV** — Python port of the Java `experiments/JSONSchema/mvn/*/instances/04-redos-pattern` input
> generator. Only the `generate`/`consume` logic and the escalating `main` are ported (no tests).
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`), or use `run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
Observed: **ReDoS** — the pattern backtracks exponentially in Python's `re` (~3.8s at depth 28 in the sandbox), so escalating depth hits the 60s watchdog (`timeout reached`). The strongest candidate in the pilot.

## 2. The instance
- **Amplifier:** catastrophic-backtracking regex `^(a+)+$` -> ReDoS in Python `re`.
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
