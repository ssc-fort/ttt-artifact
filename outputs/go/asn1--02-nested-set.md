# asn1 — 02-nested-set

- **pov**: `ASN1/go/asn1/instances/02-nested-set/pov`
- **timestamp**: 2026-08-30T12:28:25+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 40,724 is 187,027 bytes, generated in 3,301ms and consumed in 4ms
input at level 40,725 started
input at level 40,725 is 187,032 bytes, generated in 3,263ms and consumed in 0ms
input at level 40,726 started
input at level 40,726 is 187,037 bytes, generated in 3,266ms and consumed in 0ms
input at level 40,727 started
input at level 40,727 is 187,042 bytes, generated in 3,338ms and consumed in 0ms
input at level 40,728 started
input at level 40,728 is 187,047 bytes, generated in 3,216ms and consumed in 0ms
input at level 40,729 started
input at level 40,729 is 187,052 bytes, generated in 3,432ms and consumed in 0ms
input at level 40,730 started
...
timeout reached
reached level 40730
```
