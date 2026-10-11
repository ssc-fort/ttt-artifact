# 02 — nested-map  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `org.msgpack.value.impl.ImmutableArrayValueImpl.appendString / toJson (recursive Value tree)` (see `results/ttt-analysis.txt`).
> Java PoV on `msgpack-core` (org.msgpack:msgpack-core:0.9.8). Build+run with `./run-all-povs-mvn.sh msgpack-core` (needs Maven Central).

## 1. What it does
Deeply nested MessagePack fixmap(1) items `0x81 0x00 ...` -> unpackValue recurses over the map Value tree -> StackOverflowError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** msgpack-core (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/msgpack-core--02-nested-map.md` after running.
