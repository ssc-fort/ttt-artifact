# text-template — 03-wide-interpolation

- **pov**: `Templating/go/text-template/instances/03-wide-interpolation/pov`
- **timestamp**: 2026-08-30T13:26:26+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 1,818 is 1,090,800 bytes, generated in 127ms and consumed in 64,281ms
input at level 1,819 started
input at level 1,819 is 1,091,400 bytes, generated in 50ms and consumed in 61,341ms
input at level 1,820 started
input at level 1,820 is 1,092,000 bytes, generated in 47ms and consumed in 64,982ms
input at level 1,821 started
input at level 1,821 is 1,092,600 bytes, generated in 127ms and consumed in 67,946ms
input at level 1,822 started
input at level 1,822 is 1,093,200 bytes, generated in 159ms and consumed in 63,780ms
input at level 1,823 started
input at level 1,823 is 1,093,800 bytes, generated in 49ms and consumed in 64,717ms
input at level 1,824 started
...
timeout reached
reached level 1824
```
