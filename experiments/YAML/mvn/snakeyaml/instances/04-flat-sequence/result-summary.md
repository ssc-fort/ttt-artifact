# 04 — flat-sequence  (mvn PoV)

> **kind = ported** — ported from `experiments/YAML/pypi/pyyaml/instances/04-flat-sequence`.
> Java PoV on `snakeyaml` (org.yaml:snakeyaml:2.6) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh snakeyaml` (needs Maven Central).

## 1. What it does
One wide flat sequence `[1,1,...,1]` (no nesting) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** snakeyaml (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/snakeyaml--04-flat-sequence.md` after running.
