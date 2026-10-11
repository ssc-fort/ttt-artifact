# 04 — wide-struct  (pypi PoV)

> **kind = ported** — ported from `experiments/Ion/mvn/ion-java/instances/04-wide-struct`.
> Python PoV on `ion-python` via the standard escalating generate/consume harness + watchdog.
> Run `python3 pov/main.py` or `./run-all-povs-pypi.sh ion-python`.

## 1. What it does
One wide Ion struct with N fields (wide, not nested) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** ion-python (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RecursionError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/pypi/ion-python--04-wide-struct.md` after running.
