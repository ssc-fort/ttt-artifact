# titanium-json-ld — 01-nested-node-expansion

- **pov**: `json-ld/mvn/titanium-json-ld/instances/01-nested-node-expansion/pov`
- **timestamp**: 2026-08-12T23:40:38+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jsonld.Main`)

## trace

```
input at level 6,857 is 137,143 bytes, generated in 23ms and consumed in 1,835ms
input at level 6,858 started
input at level 6,858 is 137,163 bytes, generated in 24ms and consumed in 1,888ms
input at level 6,859 started
input at level 6,859 is 137,183 bytes, generated in 28ms and consumed in 1,860ms
input at level 6,860 started
input at level 6,860 is 137,203 bytes, generated in 23ms and consumed in 1,905ms
input at level 6,861 started
input at level 6,861 is 137,223 bytes, generated in 24ms and consumed in 1,852ms
input at level 6,862 started
input at level 6,862 is 137,243 bytes, generated in 24ms and consumed in 1,899ms
input at level 6,863 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.util.HashMap.putVal(HashMap.java:635)
	at java.base/java.util.HashMap.put(HashMap.java:618)
	at org.glassfish.json.JsonObjectBuilderImpl.putValueMap(JsonObjectBuilderImpl.java:209)
	at org.glassfish.json.JsonObjectBuilderImpl.add(JsonObjectBuilderImpl.java:81)
	at com.apicatalog.jsonld.expansion.ValueExpansion.expand(ValueExpansion.java:95)
	at com.apicatalog.jsonld.expansion.ScalarExpansion.expand(ScalarExpansion.java:83)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:110)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:119)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:119)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:119)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:119)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	at com.apicatalog.jsonld.expansion.Expansion.compute(Expansion.java:119)
	at com.apicatalog.jsonld.expansion.ObjectExpansion1314.expand(ObjectExpansion1314.java:919)
	at com.apicatalog.jsonld.expansion.ObjectExpansion.expand(ObjectExpansion.java:120)
	... (stack frames truncated)
```
