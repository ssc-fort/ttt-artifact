# everit-json-schema — 04-redos-pattern

- **pov**: `JSONSchema/mvn/erosb/instances/04-redos-pattern/pov`
- **timestamp**: 2026-08-12T22:54:10+1200
- **result**: other error (org.everit.json.schema.ValidationException)
- **runner**: java (`io.github.ssc_fort.pov.jsonschema.Main`)

## trace

```
input at level 4,102 started
input at level 4,103 started
input at level 4,104 started
input at level 4,105 started
input at level 4,106 started
input at level 4,107 started
input at level 4,108 started
input at level 4,109 started
input at level 4,110 started
input at level 4,111 started
input at level 4,112 started
input at level 4,113 started
...
input at level 4,086 started
input at level 4,087 started
input at level 4,088 started
input at level 4,089 started
input at level 4,090 started
input at level 4,091 started
input at level 4,092 started
input at level 4,093 started
input at level 4,094 started
input at level 4,095 started
input at level 4,096 started
input at level 4,097 started
input at level 4,098 started
input at level 4,099 started
input at level 4,100 started
input at level 4,101 started
input at level 4,102 started
input at level 4,103 started
input at level 4,104 started
input at level 4,105 started
input at level 4,106 started
input at level 4,107 started
input at level 4,108 started
input at level 4,109 started
input at level 4,110 started
input at level 4,111 started
input at level 4,112 started
timeout reached
input at level 4,113 started
reached level 4112
--- other exception stacktrace started here --- 
at input level 1 (consumption)
org.everit.json.schema.ValidationException: #: string [ab] does not match pattern ^(a+)+$
	at org.everit.json.schema.ValidationException.copy(ValidationException.java:486)
	at org.everit.json.schema.DefaultValidator.performValidation(Validator.java:76)
	at org.everit.json.schema.Schema.validate(Schema.java:152)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:142)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:108)
--- other exception stacktrace ends here --- 
other error: org.everit.json.schema.ValidationException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
org.everit.json.schema.ValidationException: #: string [ab] does not match pattern ^(a+)+$
	at org.everit.json.schema.ValidationException.copy(ValidationException.java:486)
	at org.everit.json.schema.DefaultValidator.performValidation(Validator.java:76)
	at org.everit.json.schema.Schema.validate(Schema.java:152)
	at io.github.ssc_fort.pov.jsonschema.Main.consume(Main.java:142)
	at io.github.ssc_fort.pov.jsonschema.Main.main(Main.java:108)
--- other exception stacktrace ends here --- 
other error: org.everit.json.schema.ValidationException (first seen at level 1, consumption)
```
