# phppresentation — 01-zipbomb_presentation

- **pov**: `OOXML/php/phppresentation/instances/01-zipbomb_presentation/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: out-of-memory
- **depth at failure**: n ≈ 134,217,728 (nesting depth / element count), 131,049-byte input — reached over 27 doubling steps (n = 1, 2, 4, …)
- **basis**: out-of-memory — PHP fatal 'Allowed memory size of 134217728 bytes exhausted' (memory_limit=128M, exit 255)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
#0 /home/elliott/laughter-scanner/php/harness/drivers/phppresentation/vendor/phpoffice/phppresentation/src/PhpPresentation/Reader/PowerPoint2007.php(183): ZipArchive->getFromName()
#1 {main}
```
