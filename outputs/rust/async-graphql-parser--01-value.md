# async-graphql-parser — 01-value

- **pov**: `GraphQL/rust/async-graphql-parser/instances/01-value/pov`
- **timestamp**: 2026-11-25T10:15:57+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 4,096 (nesting depth / element count), 8,203-byte input — reached over 13 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
thread 'main' (682418) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
