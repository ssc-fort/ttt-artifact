# gojsonschema — 02-nested-anyof

- **pov**: `JSONSchema/go/gojsonschema/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-30T12:53:44+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 20 is 1,585 bytes, generated in 4ms and consumed in 877,600ms
input at level 21 started
input at level 21 is 1,661 bytes, generated in 6ms and consumed in 1,763,511ms
input at level 22 started
input at level 22 is 1,737 bytes, generated in 6ms and consumed in 3,550,119ms
input at level 23 started
input at level 23 is 1,813 bytes, generated in 6ms and consumed in 7,199,254ms
input at level 24 started
input at level 24 is 1,889 bytes, generated in 16ms and consumed in 14,406,855ms
input at level 25 started
input at level 25 is 1,965 bytes, generated in 8ms and consumed in 28,648,449ms
input at level 26 started
...
timeout reached
reached level 26
```
