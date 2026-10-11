# asn1 — 04-flat-sequence

- **pov**: `ASN1/go/asn1/instances/04-flat-sequence/pov`
- **timestamp**: 2026-08-30T12:30:26+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 341,777 is 683,559 bytes, generated in 304ms and consumed in 3ms
input at level 341,778 started
input at level 341,778 is 683,561 bytes, generated in 346ms and consumed in 0ms
input at level 341,779 started
input at level 341,779 is 683,563 bytes, generated in 262ms and consumed in 0ms
input at level 341,780 started
input at level 341,780 is 683,565 bytes, generated in 332ms and consumed in 3ms
input at level 341,781 started
input at level 341,781 is 683,567 bytes, generated in 304ms and consumed in 0ms
input at level 341,782 started
input at level 341,782 is 683,569 bytes, generated in 288ms and consumed in 0ms
input at level 341,783 started
...
timeout reached
reached level 341783
```
