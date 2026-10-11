# 04 — flat-arithmetic  (Python port)

> **Python port** of the Java `experiments/XSLT-XPath/mvn/saxon-he/instances/04-flat-arithmetic` PoV — same construct,
> Python trigger `elementpath`, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh elementpath`.

## 1. Is this a DoS vulnerability?
**RecursionError (observed).** Unlike Java Saxon (bounded), elementpath recurses even on a flat left-associative `1+1+...+1` chain — a Python-specific finding, not a discriminator here.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** elementpath (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
