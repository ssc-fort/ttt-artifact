# experiments/OOXML/php/phpword — PHP PoV (phpoffice/phpword 1.4.0)

PHP port of the resource-exhaustion PoVs for `phpword`, ported from the laughter-scanner study
(`php/harness/drivers/phpword`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins phpoffice/phpword 1.4.0
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-zipbomb-document/   zipbomb_document -> out-of-memory
```

## Run one PoV
```
cd experiments/OOXML/php/phpword
composer install --no-interaction --no-scripts --no-plugins
php instances/01-zipbomb-document/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
