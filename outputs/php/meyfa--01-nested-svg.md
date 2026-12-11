# meyfa — 01-nested-svg

- **pov**: `SVG/php/meyfa/instances/01-nested-svg/pov`
- **timestamp**: 2026-12-11T20:44:52+13:00
- **result**: domain-error
- **depth at failure**: n ≈ 32,768 (nesting depth / element count), 229,422-byte input — reached over 16 doubling steps (n = 1, 2, 4, …)
- **basis**: domain error (guard) — the library refused the deepest inputs with a caught exception (a built-in bound)
- **runner**: php (laughter-scanner sweep run; bwrap no-net + ro-fs, 128M memory_limit, 64 MiB input cap, 60 s watchdog; uniform four-shape sweep)

*`n` is the attack parameter; the harness doubles it each step, so the step count is log₂(n). Per-level timings were not persisted.*

## trace

```
captured stderr tail (PHP fatal / stack-trace footer):
Warning: SimpleXMLElement::__construct(): <g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g><g in /home/elliott/laughter-scanner/php/harness/drivers/meyfa/vendor/meyfa/php-svg/src/Reading/SVGReader.php on line 29
Warning: SimpleXMLElement::__construct():                                                                                ^ in /home/elliott/laughter-scanner/php/harness/drivers/meyfa/vendor/meyfa/php-svg/src/Reading/SVGReader.php on line 29
```
