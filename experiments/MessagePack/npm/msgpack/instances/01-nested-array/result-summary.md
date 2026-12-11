# 01 — nested-array  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/MessagePack/npm/msgpack/results/findings.json`): Decoder.decode / pushArrayState / pushMapState (recursive MessagePack decode), reachable from decode.
> Node PoV on `@msgpack/msgpack` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh msgpack`.

## 1. What it does
Deeply nested MessagePack fixarray(1) items `0x91 … 0x00`: @msgpack/msgpack's decoder is iterative, so this stays bounded (no stack-overflow) — the JS decoder resists the nesting DoS that overflows recursive decoders.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** @msgpack/msgpack (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/<pkg>--01-nested-array.md` after running.
