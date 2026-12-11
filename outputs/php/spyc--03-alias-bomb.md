# spyc — 03-alias-bomb

- **pov**: `YAML/php/spyc/instances/03-alias-bomb/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: timeout
- **depth at failure**: n ≈ 262,144 (nesting depth / element count), 9,779,212-byte input — reached over 0 doubling steps (n = 1, 2, 4, …)
- **basis**: timeout — hit the 60 s watchdog without super-linear growth; the loader kept processing
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
Warning: Undefined variable $value in /home/elliott/laughter-scanner/php/harness/drivers/spyc/vendor/mustangostang/spyc/Spyc.php on line 864
Warning: Undefined variable $value in /home/elliott/laughter-scanner/php/harness/drivers/spyc/vendor/mustangostang/spyc/Spyc.php on line 864
```
