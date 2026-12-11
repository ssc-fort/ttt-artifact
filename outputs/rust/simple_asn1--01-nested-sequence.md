# simple_asn1 — 01-nested-sequence

- **pov**: `ASN1/rust/simple_asn1/instances/01-nested-sequence/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 8,192 (nesting depth / element count), 32,602-byte input — reached over 14 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
captured stderr tail (the Rust process's terminal output):
thread 'main' (74201) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
