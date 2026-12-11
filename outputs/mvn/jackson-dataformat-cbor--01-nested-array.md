# jackson-dataformat-cbor — 01-nested-array

- **pov**: `CBOR/mvn/jackson-cbor/instances/01-nested-array/pov`
- **timestamp**: 2026-08-12T22:20:52+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.cbor.Main`)

## trace

```
input at level 1,531,230 started
input at level 1,531,231 started
input at level 1,531,232 started
input at level 1,531,233 started
input at level 1,531,234 started
input at level 1,531,235 started
input at level 1,531,236 started
input at level 1,531,237 started
input at level 1,531,238 started
input at level 1,531,239 started
input at level 1,531,240 started
input at level 1,531,241 started
...
timeout reached
reached level 1531164
--- other exception stacktrace started here --- 
input at level 1,531,192 started
input at level 1,531,193 started
at input level 1001 (consumption)
com.fasterxml.jackson.core.exc.StreamConstraintsException: Document nesting depth (1001) exceeds the maximum allowed (1000, from `StreamReadConstraints.getMaxNestingDepth()`)
	at com.fasterxml.jackson.core.StreamReadConstraints._constructException(StreamReadConstraints.java:663)
	at com.fasterxml.jackson.core.StreamReadConstraints.validateNestingDepth(StreamReadConstraints.java:479)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser.createChildArrayContext(CBORParser.java:4164)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser.nextToken(CBORParser.java:1015)
	at com.fasterxml.jackson.databind.deser.std.BaseNodeDeserializer._deserializeContainerNoRecursion(JsonNodeDeserializer.java:608)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:103)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:24)
	at com.fasterxml.jackson.databind.deser.DefaultDeserializationContext.readRootValue(DefaultDeserializationContext.java:342)
	at com.fasterxml.jackson.databind.ObjectMapper._readTreeAndClose(ObjectMapper.java:5094)
	at com.fasterxml.jackson.databind.ObjectMapper.readTree(ObjectMapper.java:3363)
	at io.github.ssc_fort.pov.cbor.Main.consume(Main.java:132)
	at io.github.ssc_fort.pov.cbor.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: com.fasterxml.jackson.core.exc.StreamConstraintsException first seen at level 1001 (consumption); earlier level(s) consumed cleanly
```
