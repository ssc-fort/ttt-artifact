# phppresentation — 02-wide-shapes

- **pov**: `OOXML/php/phppresentation/instances/02-wide-shapes/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 16 (nesting depth / element count), 4,915-byte input — reached over 5 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a caught exception (a built-in bound)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: guarded).
reached n=16 (4,915 B) over 5 doubling steps.
```
