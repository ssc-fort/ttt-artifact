# msgpack — 01-nested-array

- **pov**: `MessagePack/go/msgpack/instances/01-nested-array/pov`
- **timestamp**: 2026-08-30T13:04:05+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 14,750 is 14,751 bytes, generated in 8,287ms and consumed in 2,829ms
input at level 14,751 started
input at level 14,751 is 14,752 bytes, generated in 8,250ms and consumed in 2,733ms
input at level 14,752 started
input at level 14,752 is 14,753 bytes, generated in 7,881ms and consumed in 2,667ms
input at level 14,753 started
input at level 14,753 is 14,754 bytes, generated in 7,902ms and consumed in 2,696ms
input at level 14,754 started
input at level 14,754 is 14,755 bytes, generated in 7,920ms and consumed in 2,848ms
input at level 14,755 started
input at level 14,755 is 14,756 bytes, generated in 8,004ms and consumed in 3,939ms
input at level 14,756 started
...
timeout reached
reached level 14756
```
