# experiments/ASN1/php/phpasn1 — PHP PoV (fgrosse/phpasn1 2.5.0)

PHP port of the resource-exhaustion PoVs for `phpasn1`, ported from the laughter-scanner study
(`php/harness/drivers/phpasn1`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins fgrosse/phpasn1 2.5.0
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-seq/   nested_seq -> out-of-memory
```

## Run one PoV
```
cd experiments/ASN1/php/phpasn1
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-seq/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
