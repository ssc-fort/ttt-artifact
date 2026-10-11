# 01 — nested-list  (Python new-format PoV)

> **New-format PoV** (kind = **manual**) on the Python library `pickle` (Pickle) — a format with no
> Java counterpart in this repo. `pov/main.py` has `generate`/`consume` + escalating `main` (no tests).
> Verdict below is from a **real sandbox run**. Run `python3 pov/main.py` or `./run-all-povs.sh pickle`.

## 1. Is this a DoS vulnerability?
**Bounded (no DoS).** CPython's unpickler builds nested lists via a stack (`MARK`/`APPENDS`), not recursion — deeply nested pickles load in O(n). Pickle's real risk is arbitrary code execution on load, not a traversal DoS; that is out of scope here.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pickle (`consume`).
- **Provenance:** `manual` — hand-designed; the library is hardened / non-recursive, so not traceable to a TTT finding.

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
