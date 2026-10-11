# 02 — nested-map  (Python port)

> **Python port** of the Java `experiments/CBOR/mvn/*/instances/02-nested-map` PoV — same input generator,
> Python trigger, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
**Bounded / defended (observed).** Same nesting-depth guard applies to maps.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** cbor2 (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError` / `MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
