# 02 — nested-fragments  (Python port)

> **Python port** of the Java `experiments/GraphQL/mvn/*/instances/02-nested-fragments` PoV — same input generator,
> Python trigger, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh`.

## 1. Is this a DoS vulnerability?
**Bounded (observed, no blow-up to depth 18).** graphql-core's validation does not expand nested fragments 2^n here — unlike the Java graphql-java candidate.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** graphql-core (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError` / `MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
