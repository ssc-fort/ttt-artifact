# asn1 — 03-nested-tagged

- **pov**: `ASN1/go/asn1/instances/03-nested-tagged/pov`
- **timestamp**: 2026-08-30T12:29:26+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 40,499 is 185,902 bytes, generated in 3,298ms and consumed in 3ms
input at level 40,500 started
input at level 40,500 is 185,907 bytes, generated in 3,441ms and consumed in 0ms
input at level 40,501 started
input at level 40,501 is 185,912 bytes, generated in 3,309ms and consumed in 0ms
input at level 40,502 started
input at level 40,502 is 185,917 bytes, generated in 3,380ms and consumed in 0ms
input at level 40,503 started
input at level 40,503 is 185,922 bytes, generated in 3,300ms and consumed in 0ms
input at level 40,504 started
input at level 40,504 is 185,927 bytes, generated in 3,152ms and consumed in 0ms
input at level 40,505 started
...
timeout reached
reached level 40505
```
