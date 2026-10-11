# 03 — wide-array  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Python PoV on `pypdf` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh pypdf`.

## 1. What it does
One flat PDF array of N zeros (wide, not nested) -> bounded work.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pypdf (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/pypdf--03-wide-array.md` after running.
