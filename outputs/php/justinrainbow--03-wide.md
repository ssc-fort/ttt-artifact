# justinrainbow — 03-wide

- **pov**: `JSONSchema/php/justinrainbow/instances/03-wide/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 262,144 (nesting depth / element count), 3,034,619-byte input — reached over 18 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/harness_rt.php(72): {closure:/home/elliott/laughter-scanner/php/harness/sweep-drivers/justinrainbow/driver.php:62}()
#1 {main}
```
