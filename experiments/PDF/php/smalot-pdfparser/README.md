# experiments/PDF/php/smalot-pdfparser — PHP PoV (smalot/pdfparser 2.13.1)

PHP port of the resource-exhaustion PoVs for `smalot-pdfparser`, ported from the laughter-scanner study
(`php/harness/drivers/smalot-pdfparser`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins smalot/pdfparser 2.13.1
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-objstm-array/   objstm_array -> out-of-memory
  instances/02-objstm-dict/   objstm_dict -> out-of-memory
```

## Run one PoV
```
cd experiments/PDF/php/smalot-pdfparser
composer install --no-interaction --no-scripts --no-plugins
php instances/01-objstm-array/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
