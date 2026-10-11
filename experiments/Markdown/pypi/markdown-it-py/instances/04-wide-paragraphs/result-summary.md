# 04 — wide-paragraphs  (Python port)

> **Python port** of the Java `experiments/Markdown/mvn/commonmark/instances/04-wide-paragraphs` PoV — same construct,
> Python trigger `markdown-it-py`, escalating `main` only (no tests). Verdict below is from a **real sandbox run**.
> Run `python3 pov/main.py` (after `pip install -r requirements.txt`) or `./run-all-povs.sh markdown-it-py`.

## 1. Is this a DoS vulnerability?
**Bounded (no DoS).** Many sibling paragraphs parse iteratively — the discriminator.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** markdown-it-py (`consume`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
