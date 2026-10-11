# 03 — wide-fields  (mvn PoV)

> **kind = manual** — hand-crafted discriminator.
> Java PoV on `protobuf-java` (com.google.protobuf:protobuf-java:4.28.3). Build+run with `./run-all-povs-mvn.sh protobuf-java` (needs Maven Central).

## 1. What it does
Many flat varint fields `0x08 0x00` (wide, not nested) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** protobuf-java (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow / out-of-memory / timeout / other error / other. Expected: 01 -> `other error` (depth guard), 02 -> `stackoverflow` (raised limit), 03 -> bounded. Verdict in `outputs/mvn/protobuf-java--03-wide-fields.md` after running.
