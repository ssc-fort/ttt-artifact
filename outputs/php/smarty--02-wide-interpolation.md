# smarty — 02-wide-interpolation

- **pov**: `Templating/php/smarty/instances/02-wide-interpolation/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: time-blowout
- **depth at failure**: n ≈ 65,536 (nesting depth / element count), 262,144-byte input — reached over 16 doubling steps (n = 1, 2, 4, …)
- **basis**: time blowout — hit the 60 s watchdog with super-linear load-time growth
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
no process-level failure captured (sweep signal: time_blowout).
reached n=65,536 (262,144 B) over 16 doubling steps.
```
