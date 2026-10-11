# msgpack — 02-nested-map

- **pov**: `MessagePack/go/msgpack/instances/02-nested-map/pov`
- **timestamp**: 2026-08-30T13:05:06+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 10,515 is 31,546 bytes, generated in 12,057ms and consumed in 2,713ms
input at level 10,516 started
input at level 10,516 is 31,549 bytes, generated in 11,660ms and consumed in 3,245ms
input at level 10,517 started
input at level 10,517 is 31,552 bytes, generated in 11,495ms and consumed in 3,342ms
input at level 10,518 started
input at level 10,518 is 31,555 bytes, generated in 11,864ms and consumed in 3,576ms
input at level 10,519 started
input at level 10,519 is 31,558 bytes, generated in 11,962ms and consumed in 2,761ms
input at level 10,520 started
input at level 10,520 is 31,561 bytes, generated in 12,249ms and consumed in 3,037ms
input at level 10,521 started
...
timeout reached
reached level 10521
```
