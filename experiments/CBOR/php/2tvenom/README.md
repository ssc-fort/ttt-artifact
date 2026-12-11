# experiments/CBOR/php/2tvenom — PHP PoV (2tvenom/cborencode 1.0.2)

PHP port of the resource-exhaustion PoVs for `2tvenom`, ported from the laughter-scanner study
(`php/harness/drivers/2tvenom`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins 2tvenom/cborencode 1.0.2
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-array/   nested_array -> out-of-memory
  instances/02-nested-indef-array/   nested_indef_array -> out-of-memory
```

## Run one PoV
```
cd experiments/CBOR/php/2tvenom
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-array/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
