# 01 — nested-groups  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `com.google.protobuf.BinaryReader.readGroupList / AbstractMessage$Builder.mergeFrom(CodedInputStream) (nested-group recursion)`.
> Java PoV on `protobuf-java` (com.google.protobuf:protobuf-java:4.28.3). Build+run with `./run-all-povs-mvn.sh protobuf-java` (needs Maven Central).

## 1. What it does
Deeply nested Protobuf groups `0x0b...0x0c` (CVE-2024-7254). Inputs start past the default recursion limit (100), so protobuf-java's guard raises InvalidProtocolBufferException -> `other error` (the default filter).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** protobuf-java (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow / out-of-memory / timeout / other error / other. Expected: 01 -> `other error` (depth guard), 02 -> `stackoverflow` (raised limit), 03 -> bounded. Verdict in `outputs/mvn/protobuf-java--01-nested-groups.md` after running.
