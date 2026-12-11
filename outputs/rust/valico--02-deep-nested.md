# valico — 02-deep-nested

- **pov**: `JSONSchema/rust/valico/instances/02-deep-nested/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 4,096 (nesting depth / element count), 4,096-byte input — reached over 13 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
captured stderr tail (the Rust process's terminal output):
thread 'main' (66747) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
