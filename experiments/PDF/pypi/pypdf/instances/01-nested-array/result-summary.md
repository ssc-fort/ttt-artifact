# 01 — nested-array  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Python PoV on `pypdf` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh pypdf`.

## 1. What it does
A deeply nested PDF array `[[[...]]]` recurses in pypdf's read_object -> RecursionError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** pypdf (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/pypdf--01-nested-array.md` after running.
