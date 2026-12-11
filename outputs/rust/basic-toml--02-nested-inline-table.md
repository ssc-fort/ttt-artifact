# basic-toml — 02-nested-inline-table

- **pov**: `TOML/rust/basic-toml/instances/02-nested-inline-table/pov`
- **timestamp**: 2026-11-25T10:09:10+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 16,384 (nesting depth / element count), 65,539-byte input — reached over 15 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
thread 'main' (655273) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
