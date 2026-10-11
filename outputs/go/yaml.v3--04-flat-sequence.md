# yaml.v3 — 04-flat-sequence

- **pov**: `YAML/go/yaml.v3/instances/04-flat-sequence/pov`
- **timestamp**: 2026-08-30T13:41:51+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 20,204 is 40,411 bytes, generated in 2ms and consumed in 6,090ms
input at level 20,205 started
input at level 20,205 is 40,413 bytes, generated in 2ms and consumed in 5,929ms
input at level 20,206 started
input at level 20,206 is 40,415 bytes, generated in 2ms and consumed in 5,847ms
input at level 20,207 started
input at level 20,207 is 40,417 bytes, generated in 2ms and consumed in 5,845ms
input at level 20,208 started
input at level 20,208 is 40,419 bytes, generated in 1ms and consumed in 5,885ms
input at level 20,209 started
input at level 20,209 is 40,421 bytes, generated in 1ms and consumed in 5,924ms
input at level 20,210 started
...
timeout reached
reached level 20210
```
