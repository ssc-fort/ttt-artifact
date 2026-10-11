# 03 — substitution-bomb  (Python port)

> **Python port** of the Java `experiments/HOCON/mvn/*/instances/03-substitution-bomb` PoV — same input generator,
> Python trigger, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
**Bounded (observed, no blow-up to depth 26).** pyhocon does not expand `${a}${a}` concatenation exponentially — unlike the Java typesafe-config substitution-bomb.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pyhocon (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError` / `MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
