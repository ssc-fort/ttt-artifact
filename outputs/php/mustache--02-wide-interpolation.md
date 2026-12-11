# mustache — 02-wide-interpolation

- **pov**: `Templating/php/mustache/instances/02-wide-interpolation/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: timeout
- **depth at failure**: n ≈ 32,768 (nesting depth / element count), 163,840-byte input — reached over 15 doubling steps (n = 1, 2, 4, …)
- **basis**: no issue — the loader accepted every escalating input up to the 64 MiB cap without failing (bounded)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
Hard memory limit of 268435456 bytes exhausted (tried to allocate 100663296 bytes) in /home/elliott/laughter-scanner/php/harness/drivers/mustache/vendor/mustache/mustache/src/Cache/NoopCache.php on line 49
```
