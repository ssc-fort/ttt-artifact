# text-template — 01-nested-if

- **pov**: `Templating/go/text-template/instances/01-nested-if/pov`
- **timestamp**: 2026-08-30T13:24:24+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 12,925 is 206,801 bytes, generated in 22ms and consumed in 9,792ms
input at level 12,926 started
input at level 12,926 is 206,817 bytes, generated in 10ms and consumed in 8,526ms
input at level 12,927 started
input at level 12,927 is 206,833 bytes, generated in 12ms and consumed in 10,075ms
input at level 12,928 started
input at level 12,928 is 206,849 bytes, generated in 11ms and consumed in 12,244ms
input at level 12,929 started
input at level 12,929 is 206,865 bytes, generated in 11ms and consumed in 7,753ms
input at level 12,930 started
input at level 12,930 is 206,881 bytes, generated in 21ms and consumed in 8,086ms
input at level 12,931 started
...
timeout reached
reached level 12931
```
