# yaml-rust2 — 01-alias

- **pov**: `YAML/rust/yaml-rust2/instances/01-alias/pov`
- **timestamp**: 2026-11-25T10:01:34+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 16 (nesting depth / element count), 336-byte input — reached over 5 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — the Rust process aborted on a failed allocation (`memory allocation of N bytes failed`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
memory allocation of 128 bytes failed
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```
