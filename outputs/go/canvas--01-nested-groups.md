# canvas — 01-nested-groups

- **pov**: `SVG/go/canvas/instances/01-nested-groups/pov`
- **timestamp**: 2026-08-30T13:15:16+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 5,670 is 793,853 bytes, generated in 133ms and consumed in 19,847ms
input at level 5,671 started
input at level 5,671 is 793,993 bytes, generated in 92ms and consumed in 24,348ms
input at level 5,672 started
input at level 5,672 is 794,133 bytes, generated in 37ms and consumed in 28,802ms
input at level 5,673 started
input at level 5,673 is 794,273 bytes, generated in 98ms and consumed in 22,710ms
input at level 5,674 started
input at level 5,674 is 794,413 bytes, generated in 106ms and consumed in 20,842ms
input at level 5,675 started
input at level 5,675 is 794,553 bytes, generated in 89ms and consumed in 25,968ms
input at level 5,676 started
...
timeout reached
reached level 5676
```
