# networknt-json-schema-validator — 02-nested-anyof

- **pov**: `JSONSchema/mvn/networknt/instances/02-nested-anyof/pov`
- **timestamp**: 2026-08-12T22:56:54+1200
- **result**: out-of-memory
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 19 is 1,269 bytes, generated in 20ms and consumed in 154,713ms
input at level 20 started
input at level 20 is 1,333 bytes, generated in 27ms and consumed in 223,672ms
input at level 21 started
input at level 21 is 1,397 bytes, generated in 22ms and consumed in 481,409ms
input at level 22 started
input at level 22 is 1,461 bytes, generated in 21ms and consumed in 1,112,390ms
input at level 23 started
input at level 23 is 1,525 bytes, generated in 34ms and consumed in 2,508,753ms
input at level 24 started
input at level 24 is 1,589 bytes, generated in 34ms and consumed in 6,531,627ms
input at level 25 started
...
terminal exception: java.lang.OutOfMemoryError
java.lang.OutOfMemoryError: Java heap space
	at com.networknt.schema.Error$BuilderSupport.build(Error.java:386)
	at com.networknt.schema.MessageSourceError$BuilderSupport.build(MessageSourceError.java:75)
	at com.networknt.schema.keyword.TypeValidator.validate(TypeValidator.java:67)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:81)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:58)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:81)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:58)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:81)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:58)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:81)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:58)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:81)
	at com.networknt.schema.keyword.AnyOfValidator.validate(AnyOfValidator.java:58)
	at com.networknt.schema.Schema.validate(Schema.java:625)
	at com.networknt.schema.keyword.RefValidator.validate(RefValidator.java:194)
	... 2 more frame(s)
```
