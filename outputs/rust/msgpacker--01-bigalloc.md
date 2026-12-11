# msgpacker — 01-bigalloc

- **pov**: `MessagePack/rust/msgpacker/instances/01-bigalloc/pov`
- **timestamp**: 2026-11-25T10:13:51+13:00
- **result**: out-of-memory
- **depth at failure**: fixed payload, 0-byte input (does not escalate with n)
- **basis**: out-of-memory — the Rust process aborted on a failed allocation (`memory allocation of N bytes failed`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
memory allocation of 34359738360 bytes failed
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```
