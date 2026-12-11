# experiments/json-ld/php/json-ld — PHP PoV (ml/json-ld 1.2.1)

PHP port of the resource-exhaustion PoVs for `json-ld`, ported from the laughter-scanner study
(`php/harness/drivers/json-ld`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins ml/json-ld 1.2.1
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-array/   nested_array -> out-of-memory
  instances/02-nested-object/   nested_object -> out-of-memory
```

## Run one PoV
```
cd experiments/json-ld/php/json-ld
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-array/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
