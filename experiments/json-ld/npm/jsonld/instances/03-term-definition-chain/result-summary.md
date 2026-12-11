# 03 — term-definition-chain  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/json-ld/mvn/titanium-json-ld/instances/03-term-definition-chain`.
> Node PoV on `jsonld` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh jsonld`.

## 1. What it does
A wide `@context` defining N terms (linear processing, not deep) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** jsonld (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/jsonld--03-term-definition-chain.md` after running.
