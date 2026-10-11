# asn1 — 01-nested-sequence

- **pov**: `ASN1/go/asn1/instances/01-nested-sequence/pov`
- **timestamp**: 2026-08-30T12:27:24+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 40,741 is 187,112 bytes, generated in 3,557ms and consumed in 39ms
input at level 40,742 started
input at level 40,742 is 187,117 bytes, generated in 3,343ms and consumed in 1ms
input at level 40,743 started
input at level 40,743 is 187,122 bytes, generated in 3,495ms and consumed in 1ms
input at level 40,744 started
input at level 40,744 is 187,127 bytes, generated in 3,441ms and consumed in 1ms
input at level 40,745 started
input at level 40,745 is 187,132 bytes, generated in 3,545ms and consumed in 1ms
input at level 40,746 started
input at level 40,746 is 187,137 bytes, generated in 3,601ms and consumed in 1ms
input at level 40,747 started
...
timeout reached
reached level 40747
```
