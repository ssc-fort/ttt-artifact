# justinrainbow — 01-recursive-ref

- **pov**: `JSONSchema/php/justinrainbow/instances/01-recursive-ref/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: timeout
- **depth at failure**: n ≈ 549,755,813,888 (nesting depth / element count), 1-byte input — reached over 40 doubling steps (n = 1, 2, 4, …)
- **basis**: no issue — the loader accepted every escalating input up to the 64 MiB cap without failing (bounded)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: none).
reached n=549,755,813,888 (1 B) over 40 doubling steps.
```
