# protobuf-java (mvn) — Protobuf

Google's official Java Protocol Buffers runtime. TTT target: the wire-format parser (CodedInputStream.readMessage / skipField / UnknownFieldSet parsing) which recurses on nested **groups** (CVE-2024-7254). protobuf-java also has the non-recursive GC/DoS CVEs (CVE-2021-22569, CVE-2022-3171).

> **PoVs pending:** generated after `run-all-ttt-mvn.sh` produces `results/ttt-analysis.txt` (TTT-informed). Run this first, then hand back. Expected: the nested-groups amplifier hits protobuf's default recursion limit (100) -> InvalidProtocolBufferException (`other error`, a default filter), like the pypi/npm cells.
