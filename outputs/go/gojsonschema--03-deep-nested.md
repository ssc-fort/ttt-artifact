# gojsonschema — 03-deep-nested

- **pov**: `JSONSchema/go/gojsonschema/instances/03-deep-nested/pov`
- **timestamp**: 2026-08-30T12:54:45+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,253 is 182,922 bytes, generated in 26,937ms and consumed in 10,717ms
input at level 4,254 started
input at level 4,254 is 182,965 bytes, generated in 27,499ms and consumed in 10,911ms
input at level 4,255 started
input at level 4,255 is 183,008 bytes, generated in 31,032ms and consumed in 10,479ms
input at level 4,256 started
input at level 4,256 is 183,051 bytes, generated in 27,101ms and consumed in 11,038ms
input at level 4,257 started
input at level 4,257 is 183,094 bytes, generated in 33,570ms and consumed in 11,824ms
input at level 4,258 started
input at level 4,258 is 183,137 bytes, generated in 30,679ms and consumed in 13,960ms
input at level 4,259 started
...
timeout reached
reached level 4259
```
