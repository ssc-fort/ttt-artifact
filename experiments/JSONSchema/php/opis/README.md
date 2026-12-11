# experiments/JSONSchema/php/opis — PHP PoV (opis/json-schema 2.6.3)

PHP port of the resource-exhaustion PoVs for `opis`, ported from the laughter-scanner study
(`php/harness/drivers/opis`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins opis/json-schema 2.6.3
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-array/   nested_array -> out-of-memory
  instances/02-self-ref/   self_ref -> out-of-memory
```

## Run one PoV
```
cd experiments/JSONSchema/php/opis
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-array/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
