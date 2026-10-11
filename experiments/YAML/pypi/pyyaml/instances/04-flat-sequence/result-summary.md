# 04 — flat-sequence  (Python new-format PoV)

> **New-format PoV** (kind = **manual**) on the Python library `pyyaml` (YAML) — a format with no
> Java counterpart in this repo. `pov/main.py` has `generate`/`consume` + escalating `main` (no tests).
> Verdict below is from a **real sandbox run**. Run `python3 pov/main.py` or `./run-all-povs.sh pyyaml`.

## 1. Is this a DoS vulnerability?
**Bounded (no DoS).** A single wide flat sequence parses iteratively — the discriminator.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pyyaml (`consume`).
- **Provenance:** `manual` — hand-designed; the library is hardened / non-recursive, so not traceable to a TTT finding.

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
