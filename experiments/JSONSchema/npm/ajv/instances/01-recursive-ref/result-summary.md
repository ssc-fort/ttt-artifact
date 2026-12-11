# 01 — recursive-ref  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/JSONSchema/mvn/networknt/instances/01-recursive-ref`.
> Node PoV on `ajv` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh ajv`.

## 1. What it does
Self-cyclic `$ref` schema (constant): ajv resolves the cycle once -> bounded, no recursion blow-up.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** ajv (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/ajv--01-recursive-ref.md` after running.
