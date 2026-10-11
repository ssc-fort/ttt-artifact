# 01 — nested-sequence  (Python new-format PoV)

> **New-format PoV** (kind = **ttt**) on the Python library `pyyaml` (YAML) — a format with no
> Java counterpart in this repo. `pov/main.py` has `generate`/`consume` + escalating `main` (no tests).
> Verdict below is from a **real sandbox run**. Run `python3 pov/main.py` or `./run-all-povs.sh pyyaml`.

## 1. Is this a DoS vulnerability?
**RecursionError (observed).** Deeply nested flow sequences recurse through the composer/constructor (`compose_sequence_node` -> `compose_node`), the traversal the TTT analysis reports.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** pyyaml (`consume`).
- **Provenance:** `ttt` — traceable to a recursive traversal/composite in this package's `results/ttt-analysis.txt` (PyCG `--infer-topology`).

## 3. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms` (matches the Java PoVs).
Terminal: `timeout reached`, or an uncaught `RecursionError`/`MemoryError` — captured by
`run-all-povs.sh` as timeout / stackoverflow / out-of-memory into `outputs/pypi/`.
