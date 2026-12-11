# msgpack-core — 01-nested-array

- **pov**: `MessagePack/mvn/msgpack-core/instances/01-nested-array/pov`
- **timestamp**: 2026-08-12T23:09:02+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.msgpack.Main`)

## trace

```
input at level 30,882 is 30,883 bytes, generated in 0ms and consumed in 281ms
input at level 30,883 started
input at level 30,883 is 30,884 bytes, generated in 1ms and consumed in 284ms
input at level 30,884 started
input at level 30,884 is 30,885 bytes, generated in 0ms and consumed in 280ms
input at level 30,885 started
input at level 30,885 is 30,886 bytes, generated in 0ms and consumed in 285ms
input at level 30,886 started
input at level 30,886 is 30,887 bytes, generated in 0ms and consumed in 276ms
input at level 30,887 started
input at level 30,887 is 30,888 bytes, generated in 0ms and consumed in 280ms
input at level 30,888 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:631)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:650)
	... (stack frames truncated)
```
