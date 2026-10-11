# 02 — nested-dict  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Python PoV on `pypdf` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh pypdf`.

## 1. What it does
A deeply nested PDF dictionary `<< /a << /a ... >> >>` recurses in pypdf's read_object -> RecursionError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** pypdf (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/pypdf--02-nested-dict.md` after running.
