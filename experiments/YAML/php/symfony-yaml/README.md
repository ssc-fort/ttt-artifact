# experiments/YAML/php/symfony-yaml — PHP PoV (symfony/yaml 8.1.11)

PHP port of the resource-exhaustion PoVs for `symfony-yaml`, ported from the laughter-scanner study
(`php/harness/drivers/symfony-yaml`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins symfony/yaml 8.1.11
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-block-nesting/   block_nesting -> out-of-memory
```

## Run one PoV
```
cd experiments/YAML/php/symfony-yaml
composer install --no-interaction --no-scripts --no-plugins
php instances/01-block-nesting/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
