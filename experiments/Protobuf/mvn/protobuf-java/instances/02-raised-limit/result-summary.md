# 02 — raised-limit  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `com.google.protobuf.BinaryReader.readGroupList / AbstractMessage$Builder.mergeFrom(CodedInputStream) (nested-group recursion)`.
> Java PoV on `protobuf-java` (com.google.protobuf:protobuf-java:4.28.3). Build+run with `./run-all-povs-mvn.sh protobuf-java` (needs Maven Central).

## 1. What it does
Same nested groups, but parsed via a CodedInputStream with the recursion limit raised to Integer.MAX_VALUE — bypassing the default guard so the group-skip recursion overflows the stack -> StackOverflowError (the raw CVE-2024-7254 crash).

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** protobuf-java (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow / out-of-memory / timeout / other error / other. Expected: 01 -> `other error` (depth guard), 02 -> `stackoverflow` (raised limit), 03 -> bounded. Verdict in `outputs/mvn/protobuf-java--02-raised-limit.md` after running.
