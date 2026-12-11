# msgpack-core — 03-big-length-array

- **pov**: `MessagePack/mvn/msgpack-core/instances/03-big-length-array/pov`
- **timestamp**: 2026-10-06T17:14:12+1300
- **result**: out-of-memory
- **runner**: java (`io.github.ssc_fort.pov.msgpack.Main`)

## trace

```
input at level 1 started
...
terminal exception: java.lang.OutOfMemoryError
java.lang.OutOfMemoryError: Requested array size exceeds VM limit
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:648)
	at io.github.ssc_fort.pov.msgpack.Main.consume(Main.java:138)
	at io.github.ssc_fort.pov.msgpack.Main.main(Main.java:94)
```
