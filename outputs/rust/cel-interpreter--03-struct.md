# cel-interpreter — 03-struct

- **pov**: `EL/rust/cel-interpreter/instances/03-struct/pov`
- **timestamp**: 2026-11-25T10:09:36+13:00
- **result**: other error (panic)
- **depth at failure**: fixed payload, 0-byte input (does not escalate with n)
- **basis**: uncaught Rust panic (exit 101) — a library `todo!()`/unwrap, not a resource-exhaustion signal
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
thread 'main' (659001) panicked at /home/elliott/.cargo/registry/src/index.crates.io-1949cf8c6b5b557f/cel-interpreter-0.10.0/src/objects.rs:706:32:
not yet implemented: Support structs!
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```
