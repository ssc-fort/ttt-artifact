# 01 — nested-node-expansion  (NPM PoV)

> **kind = ported** — ported from the Java instance `experiments/json-ld/mvn/titanium-json-ld/instances/01-nested-node-expansion`.
> Node PoV on `jsonld` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh jsonld`.

## 1. What it does
Deeply nested node objects `{"http://ex/p":{…}}` -> jsonld.expand recurses -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** jsonld (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/jsonld--01-nested-node-expansion.md` after running.
