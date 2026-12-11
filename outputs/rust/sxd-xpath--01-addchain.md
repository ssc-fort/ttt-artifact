# sxd-xpath — 01-addchain

- **pov**: `XSLT-XPath/rust/sxd-xpath/instances/01-addchain/pov`
- **timestamp**: 2026-11-25T10:10:02+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 131,072 (nesting depth / element count), 262,145-byte input — reached over 18 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
thread 'main' (660690) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
