# 02 — nested-svg  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new SVG format.
> Python PoV on `svgelements` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh svgelements`.

## 1. What it does
Deeply nested `<svg>` elements recurse in svgelements' parser -> RecursionError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** svgelements (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/svgelements--02-nested-svg.md` after running.
