# jsonschema — 01-recursive-ref

- **pov**: `JSONSchema/go/jsonschema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-08-30T12:56:46+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 6,041 is 54,498 bytes, generated in 13,582ms and consumed in 9,599ms
input at level 6,042 started
input at level 6,042 is 54,507 bytes, generated in 12,722ms and consumed in 8,648ms
input at level 6,043 started
input at level 6,043 is 54,516 bytes, generated in 13,459ms and consumed in 8,894ms
input at level 6,044 started
input at level 6,044 is 54,525 bytes, generated in 12,957ms and consumed in 10,884ms
input at level 6,045 started
input at level 6,045 is 54,534 bytes, generated in 13,889ms and consumed in 10,390ms
input at level 6,046 started
input at level 6,046 is 54,543 bytes, generated in 17,235ms and consumed in 12,066ms
input at level 6,047 started
...
timeout reached
reached level 6047
```
