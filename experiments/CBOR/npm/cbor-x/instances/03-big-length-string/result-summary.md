# 03 — big-length-string  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/CBOR/npm/cbor-x/results/findings.json`): Decoder.decode / readObject (recursive CBOR value decode), reachable from decode.
> Node PoV on `cbor-x` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh cbor-x`.

## 1. What it does
CBOR text string declaring a 2^64-1 length with 1 byte of data -> decoder rejects (truncated) -> precondition.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** cbor-x (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/cbor-x--03-big-length-string.md` after running.
