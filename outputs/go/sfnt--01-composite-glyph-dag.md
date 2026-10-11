# sfnt — 01-composite-glyph-dag

- **pov**: `TTF/go/sfnt/instances/01-composite-glyph-dag/pov`
- **timestamp**: 2026-08-30T13:29:28+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 3 is 812 bytes, generated in 8ms and consumed in 148ms
input at level 4 started
input at level 4 is 904 bytes, generated in 6ms and consumed in 1,943ms
input at level 5 started
input at level 5 is 996 bytes, generated in 13ms and consumed in 12,231ms
input at level 6 started
input at level 6 is 1,088 bytes, generated in 10ms and consumed in 77,497ms
input at level 7 started
input at level 7 is 1,180 bytes, generated in 14ms and consumed in 633,965ms
input at level 8 started
input at level 9 started
input at level 10 started
...
timeout reached
reached level 10
--- other exception stacktrace started here --- 
at input level 8 (consumption)
unsupported-compound-glyph: sfnt: unsupported compound glyph
--- other exception stacktrace ends here --- 
consumer rejected generated inputs; first at level 8: unsupported-compound-glyph
```
