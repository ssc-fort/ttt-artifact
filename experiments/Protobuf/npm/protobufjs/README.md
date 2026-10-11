# protobufjs (npm) — Protobuf

protobufjs — the de-facto Protocol Buffers runtime for JS. TTT target: the wire reader `Reader.skipType`, which recurses on nested **groups** (wire-type 3) — the CVE-2024-7254 vector.

> **Default-filter finding:** protobufjs 7.2.5+ added a **max recursion-depth guard** ("max depth exceeded"); nested-groups input is rejected -> bounded (no stack-overflow) on a current runtime. Pre-patch versions overflow the stack. No entity-expansion vector exists (flat binary).
