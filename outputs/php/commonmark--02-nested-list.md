# commonmark — 02-nested-list

- **pov**: `Markdown/php/commonmark/instances/02-nested-list/pov`
- **timestamp**: 2026-11-25T19:32:08+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 4,096 (nesting depth / element count), 16,789,504-byte input — reached over 13 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — the run's stderr matched PHP's `Allowed memory size of 134217728 bytes exhausted` fatal (memory_limit = 128M), exit 255
- **runner**: php (laughter-scanner sandboxed run; bwrap no-net + ro-fs, memory_limit=128M, 64 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (last lines only; the PHP fatal error line precedes these,
so this is the stack-trace footer that followed it — see **basis** above):
Stack trace:
#0 /home/elliott/laughter-scanner/php/harness/harness_rt.php(57): {closure:/home/elliott/laughter-scanner/php/harness/drivers/commonmark/driver.php:18}()
#1 {main}
```
