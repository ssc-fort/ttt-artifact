# canvas — 03-wide-rects

- **pov**: `SVG/go/canvas/instances/03-wide-rects/pov`
- **timestamp**: 2026-08-30T13:17:18+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,970 is 1,379,046 bytes, generated in 60ms and consumed in 59,223ms
input at level 1,971 started
input at level 1,971 is 1,379,746 bytes, generated in 84ms and consumed in 59,852ms
input at level 1,972 started
input at level 1,972 is 1,380,446 bytes, generated in 151ms and consumed in 59,836ms
input at level 1,973 started
input at level 1,973 is 1,381,146 bytes, generated in 115ms and consumed in 62,695ms
input at level 1,974 started
input at level 1,974 is 1,381,846 bytes, generated in 175ms and consumed in 61,356ms
input at level 1,975 started
input at level 1,975 is 1,382,546 bytes, generated in 182ms and consumed in 60,231ms
input at level 1,976 started
...
timeout reached
reached level 1976
```
