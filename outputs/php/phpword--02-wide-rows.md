# phpword — 02-wide-rows

- **pov**: `OOXML/php/phpword/instances/02-wide-rows/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 65,536 (nesting depth / element count), 2,229,462-byte input — reached over 16 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/drivers/phpword/vendor/phpoffice/phpword/src/PhpWord/Reader/Word2007/AbstractPart.php(323): PhpOffice\PhpWord\Element\AbstractContainer->__call()
#1 {main}
```
