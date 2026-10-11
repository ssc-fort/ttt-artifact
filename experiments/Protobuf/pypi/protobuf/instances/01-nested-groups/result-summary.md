# 01 — nested-groups  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new Protobuf format (CVE-2024-7254 vector).
> Python PoV on `protobuf` via the standard escalating harness + watchdog. Run `python3 pov/main.py` or `./run-all-povs-pypi.sh Protobuf/pypi`.

## 1. What it does
Deeply nested Protobuf groups `0x0b...0x0c` (CVE-2024-7254 vector). Inputs start past the default depth-100 limit, so protobuf's guard raises DecodeError -> classified `other error` (the default filter). On a pre-patch runtime this same input overflows the stack.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** protobuf (`consume`).

## 3. Outcome
Current runtime enforces the default depth limit (guard) -> `other error` (DecodeError) for the nested-groups amplifier; bounded for the discriminator. Verdict in `outputs/pypi/protobuf--01-nested-groups.md` after running.
