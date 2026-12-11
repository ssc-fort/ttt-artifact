# msgpack-core — 02-nested-map

- **pov**: `MessagePack/mvn/msgpack-core/instances/02-nested-map/pov`
- **timestamp**: 2026-08-12T23:09:09+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.msgpack.Main`)

## trace

```
input at level 24,705 is 49,411 bytes, generated in 7ms and consumed in 309ms
input at level 24,706 started
input at level 24,706 is 49,413 bytes, generated in 7ms and consumed in 309ms
input at level 24,707 started
input at level 24,707 is 49,415 bytes, generated in 7ms and consumed in 316ms
input at level 24,708 started
input at level 24,708 is 49,417 bytes, generated in 7ms and consumed in 313ms
input at level 24,709 started
input at level 24,709 is 49,419 bytes, generated in 7ms and consumed in 317ms
input at level 24,710 started
input at level 24,710 is 49,421 bytes, generated in 8ms and consumed in 316ms
input at level 24,711 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:658)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	at org.msgpack.core.MessageUnpacker.unpackValue(MessageUnpacker.java:660)
	... (stack frames truncated)
```
