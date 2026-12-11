# owned_ttf_parser — 01-composite-glyph-dag

- **pov**: `TTF/rust/owned_ttf_parser/instances/01-composite-glyph-dag/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 1,099,511,627,776 (nesting depth / element count), 1,310,904-byte input — reached over 41 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a normal error (a built-in bound), and escalation continued
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
no process-level failure captured (sweep signal: guarded).
reached level n=1,099,511,627,776 (1,310,904 B) over 41 doubling steps; the loader refused the deepest inputs with a bound.
```
