# jsonschema — 01-recursive-ref

- **pov**: `JSONSchema/rust/jsonschema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: timeout
- **depth at failure**: n ≈ 134,217,728 (nesting depth / element count), 134,217,728-byte input — reached over 28 doubling steps (n = 1, 2, 4, …)
- **basis**: no issue — the loader accepted every escalating input up to the 128 MiB cap without any failure (bounded)
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
no process-level failure captured (sweep signal: none).
reached level n=134,217,728 (134,217,728 B) over 28 doubling steps; the loader accepted every input up to the budget.
```
