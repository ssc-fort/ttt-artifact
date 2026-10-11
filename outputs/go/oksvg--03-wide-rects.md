# oksvg — 03-wide-rects

- **pov**: `SVG/go/oksvg/instances/03-wide-rects/pov`
- **timestamp**: 2026-08-30T13:20:21+1200
- **result**: timeout
- **runner**: go (`-escalate -cap 4`; a watchdog abort at the cap is reported out-of-memory)

## trace

```
input at level 2,719 is 1,903,346 bytes, generated in 421ms and consumed in 43,880ms
input at level 2,720 started
input at level 2,720 is 1,904,046 bytes, generated in 197ms and consumed in 43,806ms
input at level 2,721 started
input at level 2,721 is 1,904,746 bytes, generated in 469ms and consumed in 44,203ms
input at level 2,722 started
input at level 2,722 is 1,905,446 bytes, generated in 276ms and consumed in 44,258ms
input at level 2,723 started
input at level 2,723 is 1,906,146 bytes, generated in 266ms and consumed in 43,765ms
input at level 2,724 started
input at level 2,724 is 1,906,846 bytes, generated in 352ms and consumed in 43,499ms
input at level 2,725 started
...
timeout reached
reached level 2725
```
