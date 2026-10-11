# gojsonschema — 01-recursive-ref

- **pov**: `JSONSchema/go/gojsonschema/instances/01-recursive-ref/pov`
- **timestamp**: 2026-08-30T12:52:43+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 7,501 is 67,656 bytes, generated in 17,460ms and consumed in 3,549ms
input at level 7,502 started
input at level 7,502 is 67,665 bytes, generated in 17,967ms and consumed in 3,858ms
input at level 7,503 started
input at level 7,503 is 67,674 bytes, generated in 17,271ms and consumed in 4,151ms
input at level 7,504 started
input at level 7,504 is 67,683 bytes, generated in 18,426ms and consumed in 3,949ms
input at level 7,505 started
input at level 7,505 is 67,692 bytes, generated in 17,380ms and consumed in 3,799ms
input at level 7,506 started
input at level 7,506 is 67,701 bytes, generated in 17,115ms and consumed in 4,340ms
input at level 7,507 started
...
timeout reached
reached level 7507
```
