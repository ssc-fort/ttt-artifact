# experiments/ASN1/php/sop-asn1 — PHP PoV (sop/asn1 4.1.2)

PHP port of the resource-exhaustion PoVs for `sop-asn1`, ported from the laughter-scanner study
(`php/harness/drivers/sop-asn1`). Each instance's `pov/main.php` carries `generate($n)` +
`consume($data)` and an escalating runner; the target package is pinned in `composer.json`.
No tests are ported.

```
composer.json      pins sop/asn1 4.1.2
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-def-seq/   nested_def_seq -> out-of-memory
  instances/02-nested-indef-seq/   nested_indef_seq -> out-of-memory
```

## Run one PoV
```
cd experiments/ASN1/php/sop-asn1
composer install --no-interaction --no-scripts --no-plugins
php instances/01-nested-def-seq/pov/main.php
```
The runner escalates the input and ends on an uncatchable fatal (`Allowed memory size …
exhausted` = out-of-memory, or `Maximum call stack size … reached` = stack overflow) or the
60-second watchdog (`timeout reached`). Per-level output matches the other ecosystems' PoVs.
