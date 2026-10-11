# gojsonschema — 04-nested-allof

- **pov**: `JSONSchema/go/gojsonschema/instances/04-nested-allof/pov`
- **timestamp**: 2026-08-30T12:55:46+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 20 is 1,583 bytes, generated in 6ms and consumed in 605,845ms
input at level 21 started
input at level 21 is 1,659 bytes, generated in 9ms and consumed in 1,200,219ms
input at level 22 started
input at level 22 is 1,735 bytes, generated in 6ms and consumed in 2,542,364ms
input at level 23 started
input at level 23 is 1,811 bytes, generated in 7ms and consumed in 4,987,811ms
input at level 24 started
input at level 24 is 1,887 bytes, generated in 7ms and consumed in 9,548,144ms
input at level 25 started
input at level 25 is 1,963 bytes, generated in 6ms and consumed in 19,907,858ms
input at level 26 started
...
timeout reached
reached level 26
```
