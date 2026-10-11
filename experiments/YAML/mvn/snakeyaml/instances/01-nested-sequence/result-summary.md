# 01 — nested-sequence  (mvn PoV)

> **kind = ported** — ported from `experiments/YAML/pypi/pyyaml/instances/01-nested-sequence`.
> Java PoV on `snakeyaml` (org.yaml:snakeyaml:2.6) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh snakeyaml` (needs Maven Central).

## 1. What it does
Deeply nested flow sequences `[[[...]]]` drive SnakeYAML's recursive composer (guarded by the depth limit).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** snakeyaml (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/snakeyaml--01-nested-sequence.md` after running.
