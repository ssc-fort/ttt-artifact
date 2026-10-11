# 03 — alias-bomb  (mvn PoV)

> **kind = ported** — ported from `experiments/YAML/pypi/pyyaml/instances/03-alias-bomb`.
> Java PoV on `snakeyaml` (org.yaml:snakeyaml:2.6) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh snakeyaml` (needs Maven Central).

## 1. What it does
A YAML anchor/alias bomb whose aliases expand combinatorially (guarded by SnakeYAML's alias limit).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** snakeyaml (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/snakeyaml--03-alias-bomb.md` after running.
