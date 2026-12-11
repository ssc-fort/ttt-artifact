# 02 — big-length-array  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/MessagePack/npm/msgpack/results/findings.json`): Decoder.decode / pushArrayState / pushMapState (recursive MessagePack decode), reachable from decode.
> Node PoV on `@msgpack/msgpack` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh msgpack`.

## 1. What it does
A MessagePack array32 header declaring 2^32-1 elements with 1 byte of data -> decoder rejects (truncated) -> precondition.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** @msgpack/msgpack (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/<pkg>--02-big-length-array.md` after running.
