# titanium-json-ld — 03-term-definition-chain

- **pov**: `json-ld/mvn/titanium-json-ld/instances/03-term-definition-chain/pov`
- **timestamp**: 2026-08-12T23:41:49+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jsonld.Main`)

## trace

```
input at level 13,716 is 238,439 bytes, generated in 222ms and consumed in 8,125ms
input at level 13,717 started
input at level 13,717 is 238,458 bytes, generated in 246ms and consumed in 8,007ms
input at level 13,718 started
input at level 13,718 is 238,477 bytes, generated in 231ms and consumed in 7,923ms
input at level 13,719 started
input at level 13,719 is 238,496 bytes, generated in 235ms and consumed in 8,332ms
input at level 13,720 started
input at level 13,720 is 238,515 bytes, generated in 234ms and consumed in 7,779ms
input at level 13,721 started
input at level 13,721 is 238,534 bytes, generated in 230ms and consumed in 8,304ms
input at level 13,722 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.net.URI$Parser.parseAuthority(URI.java:3304)
	at java.base/java.net.URI$Parser.parseHierarchical(URI.java:3240)
	at java.base/java.net.URI$Parser.parse(URI.java:3196)
	at java.base/java.net.URI.<init>(URI.java:645)
	at java.base/java.net.URI.create(URI.java:930)
	at com.apicatalog.jsonld.uri.UriUtils.create(UriUtils.java:58)
	at com.apicatalog.jsonld.uri.UriUtils.isNotURI(UriUtils.java:83)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:378)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	at com.apicatalog.jsonld.expansion.UriExpansion.expand(UriExpansion.java:140)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:372)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	at com.apicatalog.jsonld.expansion.UriExpansion.expand(UriExpansion.java:140)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:372)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	at com.apicatalog.jsonld.expansion.UriExpansion.expand(UriExpansion.java:140)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:372)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	at com.apicatalog.jsonld.expansion.UriExpansion.expand(UriExpansion.java:140)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:372)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	at com.apicatalog.jsonld.expansion.UriExpansion.expand(UriExpansion.java:140)
	at com.apicatalog.jsonld.context.TermDefinitionBuilder.create(TermDefinitionBuilder.java:372)
	at com.apicatalog.jsonld.expansion.UriExpansion.initPropertyContext(UriExpansion.java:183)
	... (stack frames truncated)
```
