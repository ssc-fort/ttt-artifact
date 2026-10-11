# 04 — flat-sequence  (Python port)

> **Python port** of the Java `experiments/ASN1/mvn/bouncycastle/instances/04-flat-sequence` PoV — same construct,
> Python trigger `asn1crypto`, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh asn1crypto`.

## 1. Is this a DoS vulnerability?
**Bounded (no DoS).** A single wide `SEQUENCE` of `n` NULLs parses iteratively — the discriminator.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** asn1crypto (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
