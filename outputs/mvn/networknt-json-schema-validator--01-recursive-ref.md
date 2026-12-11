# networknt-json-schema-validator — 01-recursive-ref

- **pov**: `JSONSchema/mvn/networknt/instances/01-recursive-ref/pov`
- **timestamp**: 2026-08-12T22:55:52+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 11,504 started
input at level 11,505 started
input at level 11,506 started
input at level 11,507 started
input at level 11,508 started
input at level 11,509 started
input at level 11,510 started
input at level 11,511 started
input at level 11,512 started
input at level 11,513 started
input at level 11,514 started
input at level 11,515 started
...
timeout reached
reached level 11515
--- other exception stacktrace started here --- 
at input level 500 (consumption)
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
	at com.networknt.schema.Schema.deserialize(Schema.java:1191)
	at com.networknt.schema.Schema.validate(Schema.java:816)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:147)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:109)
--- other exception stacktrace ends here --- 
note: tools.jackson.core.exc.StreamConstraintsException first seen at level 500 (consumption); earlier level(s) consumed cleanly
```
