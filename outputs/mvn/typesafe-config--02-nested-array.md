# typesafe-config — 02-nested-array

- **pov**: `HOCON/mvn/typesafe-config/instances/02-nested-array/pov`
- **timestamp**: 2026-08-12T22:45:30+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.hocon.Main`)

## trace

```
input at level 15,431 started
input at level 15,432 started
input at level 15,433 started
input at level 15,434 started
input at level 15,435 started
input at level 15,436 started
input at level 15,437 started
input at level 15,438 started
input at level 15,439 started
input at level 15,440 started
input at level 15,441 started
input at level 15,442 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.util.LinkedList.pop(LinkedList.java:812)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.nextCharRaw(Tokenizer.java:162)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.nextCharAfterWhitespace(Tokenizer.java:211)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.pullNextToken(Tokenizer.java:579)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.queueNextToken(Tokenizer.java:660)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.next(Tokenizer.java:678)
	at com.typesafe.config.impl.Tokenizer$TokenIterator.next(Tokenizer.java:63)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.popToken(ConfigDocumentParser.java:45)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.nextToken(ConfigDocumentParser.java:51)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.nextTokenCollectingWhitespace(ConfigDocumentParser.java:65)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.consolidateValues(ConfigDocumentParser.java:140)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseArray(ConfigDocumentParser.java:553)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseValue(ConfigDocumentParser.java:249)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.consolidateValues(ConfigDocumentParser.java:152)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseArray(ConfigDocumentParser.java:553)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseValue(ConfigDocumentParser.java:249)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.consolidateValues(ConfigDocumentParser.java:152)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseArray(ConfigDocumentParser.java:553)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseValue(ConfigDocumentParser.java:249)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.consolidateValues(ConfigDocumentParser.java:152)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseArray(ConfigDocumentParser.java:553)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseValue(ConfigDocumentParser.java:249)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.consolidateValues(ConfigDocumentParser.java:152)
	at com.typesafe.config.impl.ConfigDocumentParser$ParseContext.parseArray(ConfigDocumentParser.java:553)
	... (stack frames truncated)
```
