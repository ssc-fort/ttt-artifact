# ion-go — 03-nested-sexp

- **pov**: `Ion/go/ion-go/instances/03-nested-sexp/pov`
- **timestamp**: 2026-08-30T12:45:38+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 8,585 is 343,401 bytes, generated in 125ms and consumed in 17,936ms
input at level 8,586 started
input at level 8,586 is 343,441 bytes, generated in 16ms and consumed in 9,821ms
input at level 8,587 started
input at level 8,587 is 343,481 bytes, generated in 19ms and consumed in 10,203ms
input at level 8,588 started
input at level 8,588 is 343,521 bytes, generated in 39ms and consumed in 17,301ms
input at level 8,589 started
input at level 8,589 is 343,561 bytes, generated in 18ms and consumed in 9,695ms
input at level 8,590 started
input at level 8,590 is 343,601 bytes, generated in 18ms and consumed in 9,725ms
input at level 8,591 started
...
timeout reached
reached level 8591
```
