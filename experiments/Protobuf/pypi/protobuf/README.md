# protobuf (pypi) — Protobuf

Google's official Python Protocol Buffers runtime. TTT target: the wire-format parser (Message.ParseFromString -> _InternalParse) which recurses when skipping nested **groups** (wire-type 3/4) in unknown fields — the CVE-2024-7254 vector.

> **Default-filter finding (case 1 in filters.md):** protobuf enforces a **recursion/nesting depth limit (default 100)**; inputs past it raise `DecodeError` ("too many levels of nesting") rather than overflowing the stack. The nested-groups PoV therefore lands as `other error` on a current runtime — the CVE-2024-7254 stack-overflow only reproduces on pre-patch versions. Protobuf has **no entity-expansion** vector (flat, length-prefixed binary — no entities/aliases); its non-recursive amplification DoS are the GC/OOM CVEs (CVE-2021-22569 Java, CVE-2022-1941 C++/Python).
