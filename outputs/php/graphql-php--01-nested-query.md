# graphql-php — 01-nested-query

- **pov**: `GraphQL/php/graphql-php/instances/01-nested-query/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 8,192 (nesting depth / element count), 24,576-byte input — reached over 14 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a caught exception (a built-in bound)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: guarded).
reached n=8,192 (24,576 B) over 14 doubling steps.
```
