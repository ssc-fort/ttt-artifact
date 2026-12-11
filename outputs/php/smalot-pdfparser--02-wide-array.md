# smalot-pdfparser — 02-wide-array

- **pov**: `PDF/php/smalot-pdfparser/instances/02-wide-array/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 8,388,608 (nesting depth / element count), 16,777,422-byte input — reached over 23 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/drivers/smalot-pdfparser/vendor/smalot/pdfparser/src/Smalot/PdfParser/Element/ElementArray.php(112): preg_match()
#1 {main}
```
