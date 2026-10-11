# jsonschema — 03-deep-nested

- **pov**: `JSONSchema/go/jsonschema/instances/03-deep-nested/pov`
- **timestamp**: 2026-08-30T12:58:01+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 632 is 27,219 bytes, generated in 2,103ms and consumed in 379,463ms
input at level 633 started
input at level 633 is 27,262 bytes, generated in 635ms and consumed in 337,552ms
input at level 634 started
input at level 634 is 27,305 bytes, generated in 1,021ms and consumed in 337,782ms
input at level 635 started
input at level 635 is 27,348 bytes, generated in 907ms and consumed in 338,300ms
input at level 636 started
input at level 636 is 27,391 bytes, generated in 996ms and consumed in 346,374ms
input at level 637 started
input at level 637 is 27,434 bytes, generated in 1,022ms and consumed in 315,557ms
input at level 638 started
...
timeout reached
reached level 638
```
