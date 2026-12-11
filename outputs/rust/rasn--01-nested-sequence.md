# rasn — 01-nested-sequence

- **pov**: `ASN1/rust/rasn/instances/01-nested-sequence/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 8,388,608 (nesting depth / element count), 123,234,127-byte input — reached over 24 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a normal error (a built-in bound), and escalation continued
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
no process-level failure captured (sweep signal: guarded).
reached level n=8,388,608 (123,234,127 B) over 24 doubling steps; the loader refused the deepest inputs with a bound.
```
