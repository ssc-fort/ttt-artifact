# jsonschema — 02-nested-anyof

- **pov**: `JSONSchema/go/jsonschema/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-30T12:57:48+1200
- **result**: out-of-memory
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 17 is 1,141 bytes, generated in 7ms and consumed in 106,021ms
input at level 18 started
input at level 18 is 1,205 bytes, generated in 9ms and consumed in 204,060ms
input at level 19 started
input at level 19 is 1,269 bytes, generated in 17ms and consumed in 398,684ms
input at level 20 started
input at level 20 is 1,333 bytes, generated in 10ms and consumed in 784,155ms
input at level 21 started
input at level 21 is 1,397 bytes, generated in 12ms and consumed in 1,677,630ms
input at level 22 started
input at level 22 is 1,461 bytes, generated in 8ms and consumed in 3,411,262ms
input at level 23 started
...
watchdog: live heap passed 4.0 GB and is still growing -> would OOM
reached level 23
```
