# serde_yaml_ng — 02-wide-mapping

- **pov**: `YAML/rust/serde_yaml_ng/instances/02-wide-mapping/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: timeout
- **depth at failure**: n ≈ 4,194,304 (nesting depth / element count), 73,275,252-byte input — reached over 23 doubling steps (n = 1, 2, 4, …)
- **basis**: no issue — the loader accepted every escalating input up to the 128 MiB cap without any failure (bounded)
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
no process-level failure captured (sweep signal: none).
reached level n=4,194,304 (73,275,252 B) over 23 doubling steps; the loader accepted every input up to the budget.
```
