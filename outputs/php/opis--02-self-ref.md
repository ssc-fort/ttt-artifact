# opis — 02-self-ref

- **pov**: `JSONSchema/php/opis/instances/02-self-ref/pov`
- **timestamp**: 2026-11-25T19:44:35+13:00
- **result**: out-of-memory
- **depth at failure**: fixed payload, 1-byte input (does not escalate with n)
- **basis**: out-of-memory — the run's stderr matched PHP's `Allowed memory size of 134217728 bytes exhausted` fatal (memory_limit = 128M), exit 255
- **runner**: php (laughter-scanner sandboxed run; bwrap no-net + ro-fs, memory_limit=128M, 64 MiB input cap, 60 s watchdog)

*`n` is the attack parameter (nesting depth / element count); the harness doubles it each step, so the step count is log₂(n), not the depth. Per-level timings were not persisted by the study's runner.*

## trace

```
captured stderr tail (last lines only; the PHP fatal error line precedes these,
so this is the stack-trace footer that followed it — see **basis** above):
Stack trace:
#0 /home/elliott/laughter-scanner/php/harness/drivers/opis/vendor/opis/json-schema/src/Keywords/AbstractRefKeyword.php(99): Opis\JsonSchema\ValidationContext->create()
#1 {main}
```
