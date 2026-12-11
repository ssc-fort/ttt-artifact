# font-lib — 01-cmap12-range

- **pov**: `TTF/php/font-lib/instances/01-cmap12-range/pov`
- **timestamp**: 2026-11-25T19:37:36+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 2,097,152 (nesting depth / element count), 68-byte input — reached over 21 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — the run's stderr matched PHP's `Allowed memory size of 134217728 bytes exhausted` fatal (memory_limit = 128M), exit 255
- **runner**: php (laughter-scanner sandboxed run; bwrap no-net + ro-fs, memory_limit=128M, 64 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (last lines only; the PHP fatal error line precedes these,
so this is the stack-trace footer that followed it — see **basis** above):
Stack trace:
#0 /home/elliott/laughter-scanner/php/harness/drivers/font-lib/vendor/dompdf/php-font-lib/src/FontLib/Table/Table.php(87): FontLib\Table\Type\cmap->_parse()
#1 {main}
```
