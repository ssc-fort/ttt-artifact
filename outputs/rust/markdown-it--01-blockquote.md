# markdown-it — 01-blockquote

- **pov**: `Markdown/rust/markdown-it/instances/01-blockquote/pov`
- **timestamp**: 2026-11-25T10:16:27+13:00
- **result**: stackoverflow
- **depth at failure**: n ≈ 65,536 (nesting depth / element count), 131,073-byte input — reached over 17 doubling steps (n = 1, 2, 4, …)
- **basis**: stack overflow — the Rust process aborted (`has overflowed its stack` / `fatal runtime error: stack overflow`), exit 134
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (the Rust process's abort message):
thread 'main' (684735) has overflowed its stack
fatal runtime error: stack overflow, aborting
```
