# typesetting — 01-composite-glyph-dag

- **pov**: `TTF/go/typesetting/instances/01-composite-glyph-dag/pov`
- **timestamp**: 2026-08-30T13:30:35+1200
- **result**: out-of-memory
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 2 is 720 bytes, generated in 8ms and consumed in 75ms
input at level 3 started
input at level 3 is 812 bytes, generated in 7ms and consumed in 456ms
input at level 4 started
input at level 4 is 904 bytes, generated in 9ms and consumed in 4,598ms
input at level 5 started
input at level 5 is 996 bytes, generated in 18ms and consumed in 26,300ms
input at level 6 started
input at level 6 is 1,088 bytes, generated in 12ms and consumed in 128,403ms
input at level 7 started
input at level 7 is 1,180 bytes, generated in 17ms and consumed in 1,148,225ms
input at level 8 started
...
watchdog: live heap passed 4.0 GB and is still growing -> would OOM
reached level 8
```
