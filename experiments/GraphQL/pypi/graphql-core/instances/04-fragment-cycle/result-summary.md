# 04 — fragment-cycle  (Python port)

> **Python port** of the Java `experiments/GraphQL/mvn/*/instances/04-fragment-cycle` PoV — same input generator,
> Python trigger, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
**RecursionError (observed, ~depth 1500) — a real finding.** graphql-core's fragment-cycle detection recurses and overflows the stack, whereas graphql-java's `NoFragmentCycles` rejects cycles quickly.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** graphql-core (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError` / `MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
