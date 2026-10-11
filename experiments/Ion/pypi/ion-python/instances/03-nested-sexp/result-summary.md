# 03 — nested-sexp  (pypi PoV)

> **kind = ported** — ported from `experiments/Ion/mvn/ion-java/instances/03-nested-sexp`.
> Python PoV on `ion-python` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh ion-python`.

## 1. What it does
Deeply nested Ion s-expressions `((( ... )))` drive the recursive reader.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** ion-python (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/ion-python--03-nested-sexp.md` after running.
