# jackson-dataformat-cbor — 02-nested-map

- **pov**: `CBOR/mvn/jackson-cbor/instances/02-nested-map/pov`
- **timestamp**: 2026-08-12T22:21:54+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.cbor.Main`)

## trace

```
input at level 17,108 started
input at level 17,109 started
input at level 17,110 started
input at level 17,111 started
input at level 17,112 started
input at level 17,113 started
input at level 17,114 started
input at level 17,115 started
input at level 17,116 started
input at level 17,117 started
input at level 17,118 started
input at level 17,119 started
...
timeout reached
reached level 17118
--- other exception stacktrace started here --- 
input at level 17,119 started
at input level 1001 (consumption)
com.fasterxml.jackson.core.exc.StreamConstraintsException: Document nesting depth (1001) exceeds the maximum allowed (1000, from `StreamReadConstraints.getMaxNestingDepth()`)
	at com.fasterxml.jackson.core.StreamReadConstraints._constructException(StreamReadConstraints.java:663)
	at com.fasterxml.jackson.core.StreamReadConstraints.validateNestingDepth(StreamReadConstraints.java:479)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser.createChildObjectContext(CBORParser.java:4169)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser.nextToken(CBORParser.java:1024)
	at com.fasterxml.jackson.databind.deser.std.BaseNodeDeserializer._deserializeContainerNoRecursion(JsonNodeDeserializer.java:540)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:99)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:24)
	at com.fasterxml.jackson.databind.deser.DefaultDeserializationContext.readRootValue(DefaultDeserializationContext.java:342)
	at com.fasterxml.jackson.databind.ObjectMapper._readTreeAndClose(ObjectMapper.java:5094)
	at com.fasterxml.jackson.databind.ObjectMapper.readTree(ObjectMapper.java:3363)
	at io.github.ssc_fort.pov.cbor.Main.consume(Main.java:136)
	at io.github.ssc_fort.pov.cbor.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: com.fasterxml.jackson.core.exc.StreamConstraintsException first seen at level 1001 (consumption); earlier level(s) consumed cleanly
```
