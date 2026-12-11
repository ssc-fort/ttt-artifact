# typesafe-config — 01-nested-object

- **pov**: `HOCON/mvn/typesafe-config/instances/01-nested-object/pov`
- **timestamp**: 2026-08-12T22:45:10+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.hocon.Main`)

## trace

```
input at level 10,290 is 41,161 bytes, generated in 19ms and consumed in 3,837ms
input at level 10,291 started
input at level 10,291 is 41,165 bytes, generated in 23ms and consumed in 3,645ms
input at level 10,292 started
input at level 10,292 is 41,169 bytes, generated in 18ms and consumed in 3,593ms
input at level 10,293 started
input at level 10,293 is 41,173 bytes, generated in 20ms and consumed in 3,472ms
input at level 10,294 started
input at level 10,294 is 41,177 bytes, generated in 18ms and consumed in 3,419ms
input at level 10,295 started
input at level 10,295 is 41,181 bytes, generated in 20ms and consumed in 3,252ms
input at level 10,296 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:112)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseValue(ConfigParser.java:114)
	at com.typesafe.config.impl.ConfigParser$ParseContext.parseObject(ConfigParser.java:285)
	... (stack frames truncated)
```
