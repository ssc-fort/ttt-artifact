# 03 — nested-arithmetic  (Python port)

> **Python port** of the Java `experiments/XSLT-XPath/mvn/saxon-he/instances/03-nested-arithmetic` PoV — same construct,
> Python trigger `elementpath`, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh elementpath`.

## 1. Is this a DoS vulnerability?
**RecursionError (observed).** Nested arithmetic `1+(1+(...))` recurses in the parser.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** elementpath (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
