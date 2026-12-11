# swaggest — 02-deep-nested

- **pov**: `JSONSchema/php/swaggest/instances/02-deep-nested/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 4,096 (nesting depth / element count), 8,192-byte input — reached over 13 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a caught exception (a built-in bound)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: guarded).
reached n=4,096 (8,192 B) over 13 doubling steps.
```
