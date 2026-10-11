# 03 — big-length-array  (mvn PoV)

> **kind = manual** — hand-crafted discriminator.
> Java PoV on `msgpack-core` (org.msgpack:msgpack-core:0.9.8). Build+run with `./run-all-povs-mvn.sh msgpack-core` (needs Maven Central).

## 1. What it does
A MessagePack array32 header declaring 2^32-1 elements with 1 byte of data -> unpacker rejects (truncated) -> precondition.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** msgpack-core (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/msgpack-core--03-big-length-array.md` after running.
