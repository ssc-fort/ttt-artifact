# 03 — recursive-macro  (Python port)

> **Python port** of the Java `experiments/Templating/mvn/freemarker/instances/03-recursive-macro` PoV — same construct,
> Python trigger `jinja2`, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh jinja2`.

## 1. Is this a DoS vulnerability?
**RecursionError (observed).** A self-recursive macro recurses at render time.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** jinja2 (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
