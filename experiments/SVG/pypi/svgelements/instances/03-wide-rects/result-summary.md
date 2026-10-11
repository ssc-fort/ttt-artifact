# 03 — wide-rects  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new SVG format.
> Python PoV on `svgelements` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh svgelements`.

## 1. What it does
Many sibling `<rect>` elements (wide, not nested) -> bounded work.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** svgelements (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/svgelements--03-wide-rects.md` after running.
