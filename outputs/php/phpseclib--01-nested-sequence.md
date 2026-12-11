# phpseclib — 01-nested-sequence

- **pov**: `ASN1/php/phpseclib/instances/01-nested-sequence/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: timeout
- **depth at failure**: n ≈ 524,288 (nesting depth / element count), 2,604,847-byte input — reached over 20 doubling steps (n = 1, 2, 4, …)
- **basis**: timeout — hit the 60 s watchdog without super-linear growth; the loader kept processing
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: timeout).
reached n=524,288 (2,604,847 B) over 20 doubling steps.
```
