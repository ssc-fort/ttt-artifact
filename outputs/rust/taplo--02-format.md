# taplo — 02-format

- **pov**: `TOML/rust/taplo/instances/02-format/pov`
- **timestamp**: 2026-11-25T10:15:30+13:00
- **result**: timeout
- **depth at failure**: n ≈ 8,192 (nesting depth / element count), 16,386-byte input — reached over 14 doubling steps (n = 1, 2, 4, …)
- **basis**: time blowout — the 60 s watchdog fired AND per-level load time grew super-linearly (median ratio > 1.6 over ≥4 levels)
- **runner**: rust (laughter-scanner sandboxed run; bwrap no-net + ro-fs, 8 GiB heap, 128 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
(no crash output — the 60 s watchdog aborted the run while it was still consuming
 the deepest level; per-level load time was growing super-linearly)
watchdog: timeout reached
```
