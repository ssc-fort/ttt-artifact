# markdown — 02-wide-paragraphs

- **pov**: `Markdown/rust/markdown/instances/02-wide-paragraphs/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: time-blowout
- **depth at failure**: n ≈ 131,072 (nesting depth / element count), 1,068,538-byte input — reached over 18 doubling steps (n = 1, 2, 4, …)
- **basis**: time blowout — hit the 60 s watchdog with super-linear load-time growth over the escalation
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
captured stderr tail (the Rust process's terminal output):
PARSED depth-ok, now dropping
PARSED depth-ok, now dropping
```
