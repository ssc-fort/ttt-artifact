# xee-xpath — 01-nested-parens

- **pov**: `XSLT-XPath/rust/xee-xpath/instances/01-nested-parens/pov`
- **timestamp**: 2026-12-11T20:11:10+13:00
- **result**: timeout
- **depth at failure**: n ≈ 16 (nesting depth / element count), 33-byte input — reached over 5 doubling steps (n = 1, 2, 4, …)
- **basis**: timeout — hit the 60 s watchdog without super-linear growth; the loader kept processing a large input
- **runner**: rust (laughter-scanner sweep run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the sweep runner.*

## trace

```
no process-level failure captured (sweep signal: timeout).
reached level n=16 (33 B) over 5 doubling steps; the loader accepted every input up to the budget.
```
