# networknt-json-schema-validator — 03-deep-nested

- **pov**: `JSONSchema/mvn/networknt/instances/03-deep-nested/pov`
- **timestamp**: 2026-08-12T22:57:32+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 6,913 started
input at level 6,914 started
input at level 6,915 started
input at level 6,916 started
input at level 6,917 started
input at level 6,918 started
input at level 6,919 started
input at level 6,920 started
input at level 6,921 started
input at level 6,922 started
input at level 6,923 started
input at level 6,924 started
...
timeout reached
reached level 6924
--- other exception stacktrace started here --- 
at input level 250 (consumption)
tools.jackson.core.exc.StreamConstraintsException: Document nesting depth (501) exceeds the maximum allowed (500, from `StreamReadConstraints.getMaxNestingDepth()`)
	at tools.jackson.core.StreamReadConstraints._constructException(StreamReadConstraints.java:660)
	at tools.jackson.core.StreamReadConstraints.validateNestingDepth(StreamReadConstraints.java:455)
	at tools.jackson.core.json.JsonParserBase.createChildObjectContext(JsonParserBase.java:180)
	at tools.jackson.core.json.ReaderBasedJsonParser._nextAfterName(ReaderBasedJsonParser.java:832)
	at tools.jackson.core.json.ReaderBasedJsonParser.nextToken(ReaderBasedJsonParser.java:694)
	at tools.jackson.databind.deser.jackson.BaseNodeDeserializer._deserializeContainerNoRecursion(BaseNodeDeserializer.java:318)
	at tools.jackson.databind.deser.jackson.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:86)
	at tools.jackson.databind.deser.jackson.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:11)
	at tools.jackson.databind.deser.DeserializationContextExt.readRootValue(DeserializationContextExt.java:266)
	at tools.jackson.databind.ObjectMapper._readTreeAndClose(ObjectMapper.java:2676)
	at tools.jackson.databind.ObjectMapper.readTree(ObjectMapper.java:1154)
	at com.networknt.schema.serialization.BasicNodeReader.readTree(BasicNodeReader.java:42)
	at com.networknt.schema.SchemaRegistry.readTree(SchemaRegistry.java:588)
	at com.networknt.schema.SchemaRegistry.getSchema(SchemaRegistry.java:619)
	at com.networknt.schema.SchemaRegistry.getSchema(SchemaRegistry.java:605)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:147)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:109)
--- other exception stacktrace ends here --- 
note: tools.jackson.core.exc.StreamConstraintsException first seen at level 250 (consumption); earlier level(s) consumed cleanly
```
