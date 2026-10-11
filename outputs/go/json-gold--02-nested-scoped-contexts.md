# json-gold — 02-nested-scoped-contexts

- **pov**: `json-ld/go/json-gold/instances/02-nested-scoped-contexts/pov`
- **timestamp**: 2026-08-30T12:49:40+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 3,904 is 191,348 bytes, generated in 24,275ms and consumed in 14,917ms
input at level 3,905 started
input at level 3,905 is 191,397 bytes, generated in 24,121ms and consumed in 15,066ms
input at level 3,906 started
input at level 3,906 is 191,446 bytes, generated in 25,233ms and consumed in 15,902ms
input at level 3,907 started
input at level 3,907 is 191,495 bytes, generated in 25,288ms and consumed in 15,927ms
input at level 3,908 started
input at level 3,908 is 191,544 bytes, generated in 25,868ms and consumed in 15,386ms
input at level 3,909 started
input at level 3,909 is 191,593 bytes, generated in 26,957ms and consumed in 15,663ms
input at level 3,910 started
...
timeout reached
reached level 3910
```
