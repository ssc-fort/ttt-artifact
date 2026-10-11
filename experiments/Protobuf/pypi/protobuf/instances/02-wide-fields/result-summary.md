# 02 — wide-fields  (pypi PoV)

> **kind = manual** — hand-crafted for the net-new Protobuf format (CVE-2024-7254 vector).
> Python PoV on `protobuf` via the standard escalating harness + watchdog. Run `python3 pov/main.py` or `./run-all-povs-pypi.sh Protobuf/pypi`.

## 1. What it does
Many flat varint fields `0x08 0x00` (wide, not nested) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** protobuf (`consume`).

## 3. Outcome
Current runtime enforces the default depth limit (guard) -> `other error` (DecodeError) for the nested-groups amplifier; bounded for the discriminator. Verdict in `outputs/pypi/protobuf--02-wide-fields.md` after running.
