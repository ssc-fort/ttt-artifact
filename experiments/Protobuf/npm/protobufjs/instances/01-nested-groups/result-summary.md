# 01 — nested-groups  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new Protobuf format (CVE-2024-7254 vector).
> Node PoV on `protobufjs` via the shared harness. Run `node pov/main.js` or `./run-all-povs-npm.sh protobufjs`.

## 1. What it does
Deeply nested Protobuf groups `0x0b...0x0c` (CVE-2024-7254). protobufjs 7.2.5+ enforces a max-depth guard ("max depth exceeded") -> bounded (no stack-overflow) on a current runtime; pre-patch versions overflow.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** protobufjs (`consume`).

## 3. Outcome
Current runtime guards nested groups (max-depth) -> bounded (timeout); discriminator bounded.
Verdict in `outputs/npm/protobufjs--01-nested-groups.md` after running.
