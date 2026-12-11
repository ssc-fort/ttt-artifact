# tinytemplate — 02-nested

- **pov**: `Templating/rust/tinytemplate/instances/02-nested/pov`
- **timestamp**: 2026-11-25T10:18:10+13:00
- **result**: timeout
- **depth at failure**: n ≈ 262,144 (nesting depth / element count), 5,505,025-byte input — reached over 19 doubling steps (n = 1, 2, 4, …)
- **basis**: time blowout — the 60 s watchdog fired AND per-level load time grew super-linearly (median ratio > 1.6 over ≥4 levels)
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
(no crash output — the 60 s watchdog aborted the run while it was still consuming
 the deepest level; per-level load time was growing super-linearly)
watchdog: timeout reached
```
