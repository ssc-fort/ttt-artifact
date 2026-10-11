# go-yaml — 04-flat-sequence

- **pov**: `YAML/go/go-yaml/instances/04-flat-sequence/pov`
- **timestamp**: 2026-08-30T13:37:48+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 16,041 is 32,085 bytes, generated in 2ms and consumed in 8,034ms
input at level 16,042 started
input at level 16,042 is 32,087 bytes, generated in 3ms and consumed in 7,100ms
input at level 16,043 started
input at level 16,043 is 32,089 bytes, generated in 2ms and consumed in 7,636ms
input at level 16,044 started
input at level 16,044 is 32,091 bytes, generated in 2ms and consumed in 7,773ms
input at level 16,045 started
input at level 16,045 is 32,093 bytes, generated in 2ms and consumed in 8,045ms
input at level 16,046 started
input at level 16,046 is 32,095 bytes, generated in 3ms and consumed in 7,804ms
input at level 16,047 started
...
timeout reached
reached level 16047
```
