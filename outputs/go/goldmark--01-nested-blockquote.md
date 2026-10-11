# goldmark — 01-nested-blockquote

- **pov**: `Markdown/go/goldmark/instances/01-nested-blockquote/pov`
- **timestamp**: 2026-08-30T13:00:02+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 7,070 is 14,141 bytes, generated in 1ms and consumed in 24,671ms
input at level 7,071 started
input at level 7,071 is 14,143 bytes, generated in 1ms and consumed in 24,741ms
input at level 7,072 started
input at level 7,072 is 14,145 bytes, generated in 1ms and consumed in 24,487ms
input at level 7,073 started
input at level 7,073 is 14,147 bytes, generated in 4ms and consumed in 24,749ms
input at level 7,074 started
input at level 7,074 is 14,149 bytes, generated in 2ms and consumed in 24,708ms
input at level 7,075 started
input at level 7,075 is 14,151 bytes, generated in 1ms and consumed in 24,548ms
input at level 7,076 started
...
timeout reached
reached level 7076
```
