# markdown-it — 02-wide-paragraphs

- **pov**: `Markdown/rust/markdown-it/instances/02-wide-paragraphs/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 4,194,304 (nesting depth / element count), 40,831,930-byte input — reached over 23 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — the Rust process aborted (`memory allocation of N bytes failed`) against the harness's 8 GiB address-space cap
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
captured stderr tail (the Rust process's terminal output):
memory allocation of 672 bytes failed
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```
