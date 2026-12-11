# regex-automata — 02-flat-alternation

- **pov**: `Regex/rust/regex-automata/instances/02-flat-alternation/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 8,388,608 (nesting depth / element count), 16,777,217-byte input — reached over 24 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — the Rust process aborted (`memory allocation of N bytes failed`) against the harness's 8 GiB address-space cap
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
captured stderr tail (the Rust process's terminal output):
memory allocation of 1610612736 bytes failed
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```
