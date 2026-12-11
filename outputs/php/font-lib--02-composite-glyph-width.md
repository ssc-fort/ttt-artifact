# font-lib — 02-composite-glyph-width

- **pov**: `TTF/php/font-lib/instances/02-composite-glyph-width/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 524,288 (nesting depth / element count), 3,145,936-byte input — reached over 19 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/drivers/font-lib/vendor/dompdf/php-font-lib/src/FontLib/Glyph/OutlineComposite.php(35): FontLib\Glyph\OutlineComposite->parseData()
#1 {main}
```
