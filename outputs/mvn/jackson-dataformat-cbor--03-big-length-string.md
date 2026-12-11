# jackson-dataformat-cbor — 03-big-length-string

- **pov**: `CBOR/mvn/jackson-cbor/instances/03-big-length-string/pov`
- **timestamp**: 2026-08-12T22:22:56+1200
- **result**: other error (com.fasterxml.jackson.core.io.JsonEOFException)
- **runner**: java (`io.github.ssc_fort.pov.cbor.Main`)

## trace

```
input at level 14,012,953 started
input at level 14,012,954 started
input at level 14,012,955 started
input at level 14,012,956 started
input at level 14,012,957 started
input at level 14,012,958 started
input at level 14,012,959 started
input at level 14,012,960 started
input at level 14,012,961 started
input at level 14,012,962 started
input at level 14,012,963 started
input at level 14,012,964
...
input at level 14,012,926 started
input at level 14,012,927 started
input at level 14,012,928 started
input at level 14,012,929 started
input at level 14,012,930 started
input at level 14,012,931 started
input at level 14,012,932 started
input at level 14,012,933 started
input at level 14,012,934 started
input at level 14,012,935 started
input at level 14,012,936 started
input at level 14,012,937 started
input at level 14,012,938 started
input at level 14,012,939 started
input at level 14,012,940 started
input at level 14,012,941 started
input at level 14,012,942 started
input at level 14,012,943 started
other error: com.fasterxml.jackson.core.io.JsonEOFException (first seen at level 1, consumption)
input at level 14,012,944 started
input at level 14,012,945 started
input at level 14,012,946 started
input at level 14,012,947 started
input at level 14,012,948 started
input at level 14,012,949 started
input at level 14,012,950 started
input at level 14,012,951 started
input at level 14,012,952 started
input at level 14,012,953 started
input at level 14,012,954 started
input at level 14,012,955 started
input at level 14,012,956 started
input at level 14,012,957 started
input at level 14,012,958 started
input at level 14,012,959 started
input at level 14,012,960 started
input at level 14,012,961 started
input at level 14,012,962 started
input at level 14,012,963 started
input at level 14,012,964
--- other exception stacktrace started here --- 
input at level 14,011,904 started
input at level 14,011,905 started
input at level 14,011,906 started
input at level 14,011,907 started
input at level 14,011,908 started
input at level 14,011,909 started
input at level 14,011,910 started
input at level 14,011,911 started
input at level 14,011,912 started
input at level 14,011,913 started
input at level 14,011,914 started
input at level 14,011,915 started
input at level 14,011,916 started
input at level 14,011,917 started
input at level 14,011,918 started
input at level 14,011,919 started
input at level 14,011,920 started
input at level 14,011,921 started
input at level 14,011,922 started
at input level 1 (consumption)
com.fasterxml.jackson.core.io.JsonEOFException: Unexpected end-of-input for Binary value: expected 67108864 bytes, only found 2
 at [Source: (byte[])[11 bytes]; byte offset: #11]
	at com.fasterxml.jackson.core.base.ParserMinimalBase._reportInvalidEOF(ParserMinimalBase.java:643)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser._reportIncompleteBinaryRead(CBORParser.java:4117)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser._finishLongContiguousBytes(CBORParser.java:3018)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser._finishBytes(CBORParser.java:2928)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser._finishToken(CBORParser.java:2373)
	at com.fasterxml.jackson.dataformat.cbor.CBORParser.getEmbeddedObject(CBORParser.java:1870)
	at com.fasterxml.jackson.databind.deser.std.BaseNodeDeserializer._fromEmbedded(JsonNodeDeserializer.java:842)
	at com.fasterxml.jackson.databind.deser.std.BaseNodeDeserializer._deserializeAnyScalar(JsonNodeDeserializer.java:678)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:108)
	at com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer.deserialize(JsonNodeDeserializer.java:24)
	at com.fasterxml.jackson.databind.deser.DefaultDeserializationContext.readRootValue(DefaultDeserializationContext.java:342)
	at com.fasterxml.jackson.databind.ObjectMapper._readTreeAndClose(ObjectMapper.java:5094)
	at com.fasterxml.jackson.databind.ObjectMapper.readTree(ObjectMapper.java:3363)
	at io.github.ssc_fort.pov.cbor.Main.consume(Main.java:134)
	at io.github.ssc_fort.pov.cbor.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
other error: com.fasterxml.jackson.core.io.JsonEOFException (first seen at level 1, consumption)
```
