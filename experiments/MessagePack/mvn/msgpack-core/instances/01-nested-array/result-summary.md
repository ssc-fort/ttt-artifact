# 01 — nested-array  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `org.msgpack.value.impl.ImmutableArrayValueImpl.appendString / toJson (recursive Value tree)` (see `results/ttt-analysis.txt`).
> Java PoV on `msgpack-core` (org.msgpack:msgpack-core:0.9.8). Build+run with `./run-all-povs-mvn.sh msgpack-core` (needs Maven Central).

## 1. What it does
Deeply nested MessagePack fixarray(1) items `0x91 ... 0x00` -> unpackValue builds a recursive Value tree -> StackOverflowError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** msgpack-core (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/msgpack-core--01-nested-array.md` after running.
