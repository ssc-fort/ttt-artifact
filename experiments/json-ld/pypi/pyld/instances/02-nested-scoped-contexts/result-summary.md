# 02 — nested-scoped-contexts  (Python port)

> **Python port** of the Java `experiments/json-ld/mvn/*/instances/02-nested-scoped-contexts` PoV — same input generator,
> Python trigger, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
**Super-linear time (observed, ~10s at depth 150) -> watchdog timeout.** Nested scoped `@context` processing blows up in time.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** PyLD (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError` / `MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
