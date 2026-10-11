# go-yaml — 01-nested-sequence

- **pov**: `YAML/go/go-yaml/instances/01-nested-sequence/pov`
- **timestamp**: 2026-08-30T13:34:45+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 9,702 is 19,404 bytes, generated in 3ms and consumed in 15,054ms
input at level 9,703 started
input at level 9,703 is 19,406 bytes, generated in 3ms and consumed in 21,345ms
input at level 9,704 started
input at level 9,704 is 19,408 bytes, generated in 5ms and consumed in 18,117ms
input at level 9,705 started
input at level 9,705 is 19,410 bytes, generated in 3ms and consumed in 18,443ms
input at level 9,706 started
input at level 9,706 is 19,412 bytes, generated in 3ms and consumed in 11,948ms
input at level 9,707 started
input at level 9,707 is 19,414 bytes, generated in 3ms and consumed in 14,080ms
input at level 9,708 started
...
timeout reached
reached level 9708
```
