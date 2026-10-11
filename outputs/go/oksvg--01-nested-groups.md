# oksvg — 01-nested-groups

- **pov**: `SVG/go/oksvg/instances/01-nested-groups/pov`
- **timestamp**: 2026-08-30T13:18:19+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 4,795 is 671,353 bytes, generated in 85ms and consumed in 24,154ms
input at level 4,796 started
input at level 4,796 is 671,493 bytes, generated in 1,137ms and consumed in 25,137ms
input at level 4,797 started
input at level 4,797 is 671,633 bytes, generated in 76ms and consumed in 23,083ms
input at level 4,798 started
input at level 4,798 is 671,773 bytes, generated in 45ms and consumed in 25,962ms
input at level 4,799 started
input at level 4,799 is 671,913 bytes, generated in 71ms and consumed in 22,828ms
input at level 4,800 started
input at level 4,800 is 672,053 bytes, generated in 180ms and consumed in 26,370ms
input at level 4,801 started
...
timeout reached
reached level 4801
```
