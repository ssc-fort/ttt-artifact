# goldmark — 04-wide-paragraphs

- **pov**: `Markdown/go/goldmark/instances/04-wide-paragraphs/pov`
- **timestamp**: 2026-08-30T13:03:04+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 21,239 is 63,717 bytes, generated in 3ms and consumed in 5,559ms
input at level 21,240 started
input at level 21,240 is 63,720 bytes, generated in 3ms and consumed in 5,819ms
input at level 21,241 started
input at level 21,241 is 63,723 bytes, generated in 3ms and consumed in 5,770ms
input at level 21,242 started
input at level 21,242 is 63,726 bytes, generated in 3ms and consumed in 5,658ms
input at level 21,243 started
input at level 21,243 is 63,729 bytes, generated in 3ms and consumed in 5,464ms
input at level 21,244 started
input at level 21,244 is 63,732 bytes, generated in 3ms and consumed in 5,489ms
input at level 21,245 started
...
timeout reached
reached level 21245
```
