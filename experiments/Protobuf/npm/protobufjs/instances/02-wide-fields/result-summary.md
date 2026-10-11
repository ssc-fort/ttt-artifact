# 02 — wide-fields  (NPM PoV)

> **kind = manual** — hand-crafted for the net-new Protobuf format (CVE-2024-7254 vector).
> Node PoV on `protobufjs` via the shared harness. Run `node pov/main.js` or `./run-all-povs-npm.sh protobufjs`.

## 1. What it does
Many flat varint fields `0x08 0x00` (wide, not nested) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** protobufjs (`consume`).

## 3. Outcome
Current runtime guards nested groups (max-depth) -> bounded (timeout); discriminator bounded.
Verdict in `outputs/npm/protobufjs--02-wide-fields.md` after running.
