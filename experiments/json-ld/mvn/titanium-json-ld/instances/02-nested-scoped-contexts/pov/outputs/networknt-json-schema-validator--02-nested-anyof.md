# networknt-json-schema-validator — 02-nested-anyof

- **pov**: `JSONSchema/networknt/instances/02-nested-anyof/pov`
- **timestamp**: 2026-07-28T14:17:12+1200
- **result**: out-of-memory
- **main**: `io.github.ssc_fort.pov.jsonschema.Main`

## trace

```
input at level 11 is 757 bytes, generated in 14ms and consumed in 6,655ms
input at level 12 is 821 bytes, generated in 24ms and consumed in 12,509ms
input at level 13 is 885 bytes, generated in 21ms and consumed in 21,950ms
input at level 14 is 949 bytes, generated in 20ms and consumed in 23,030ms
input at level 15 is 1,013 bytes, generated in 22ms and consumed in 40,230ms
input at level 16 is 1,077 bytes, generated in 30ms and consumed in 63,245ms
input at level 17 is 1,141 bytes, generated in 21ms and consumed in 202,350ms
input at level 18 is 1,205 bytes, generated in 27ms and consumed in 273,631ms
input at level 19 is 1,269 bytes, generated in 28ms and consumed in 564,405ms
input at level 20 is 1,333 bytes, generated in 24ms and consumed in 1,145,007ms
input at level 21 is 1,397 bytes, generated in 23ms and consumed in 2,492,614ms
input at level 22 is 1,461 bytes, generated in 27ms and consumed in 6,855,151ms
...
Exception in thread "main" java.lang.OutOfMemoryError: Java heap space: failed reallocation of scalar replaced objects
	at com.networknt.schema.JsonSchema.read(JsonSchema.java:517)
	at com.networknt.schema.JsonSchema.getValidators(JsonSchema.java:1316)
	at com.networknt.schema.JsonSchema.<init>(JsonSchema.java:151)
	at com.networknt.schema.JsonSchema.from(JsonSchema.java:66)
	at com.networknt.schema.JsonSchemaFactory.doCreate(JsonSchemaFactory.java:369)
	at com.networknt.schema.JsonSchemaFactory.create(JsonSchemaFactory.java:365)
	at com.networknt.schema.ValidationContext.newSchema(ValidationContext.java:58)
	at com.networknt.schema.AnyOfValidator.<init>(AnyOfValidator.java:51)
	at com.networknt.schema.ValidatorTypeCode$$Lambda/0x000000c8010a6a80.newInstance(Unknown Source)
	at com.networknt.schema.ValidatorTypeCode.newValidator(ValidatorTypeCode.java:162)
	at com.networknt.schema.JsonMetaSchema.newValidator(JsonMetaSchema.java:496)
	at com.networknt.schema.ValidationContext.newValidator(ValidationContext.java:63)
	at com.networknt.schema.JsonSchema.read(JsonSchema.java:542)
	at com.networknt.schema.JsonSchema.getValidators(JsonSchema.java:1316)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:612)
	at com.networknt.schema.RefValidator.validate(RefValidator.java:189)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:93)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:59)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.RefValidator.validate(RefValidator.java:189)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:93)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:59)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.RefValidator.validate(RefValidator.java:189)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:93)
	at com.networknt.schema.AnyOfValidator.validate(AnyOfValidator.java:59)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
	at com.networknt.schema.RefValidator.validate(RefValidator.java:189)
	at com.networknt.schema.JsonSchema.validate(JsonSchema.java:616)
```
