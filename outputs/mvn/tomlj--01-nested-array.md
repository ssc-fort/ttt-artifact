# tomlj — 01-nested-array

- **pov**: `TOML/mvn/tomlj/instances/01-nested-array/pov`
- **timestamp**: 2026-08-12T23:25:48+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.toml.Main`)

## trace

```
input at level 720 is 14,405 bytes, generated in 27ms and consumed in 1,872ms
input at level 721 started
input at level 721 is 14,425 bytes, generated in 21ms and consumed in 1,879ms
input at level 722 started
input at level 722 is 14,445 bytes, generated in 20ms and consumed in 1,875ms
input at level 723 started
input at level 723 is 14,465 bytes, generated in 21ms and consumed in 1,891ms
input at level 724 started
input at level 724 is 14,485 bytes, generated in 20ms and consumed in 1,857ms
input at level 725 started
input at level 725 is 14,505 bytes, generated in 21ms and consumed in 1,922ms
input at level 726 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.antlr.v4.runtime.atn.LexerATNSimulator.evaluatePredicate(LexerATNSimulator.java:592)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.getEpsilonTarget(LexerATNSimulator.java:507)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.closure(LexerATNSimulator.java:453)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.closure(LexerATNSimulator.java:435)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.closure(LexerATNSimulator.java:455)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.closure(LexerATNSimulator.java:435)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.closure(LexerATNSimulator.java:455)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.getReachableConfigSet(LexerATNSimulator.java:342)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.computeTargetState(LexerATNSimulator.java:277)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.execATN(LexerATNSimulator.java:204)
	at org.antlr.v4.runtime.atn.LexerATNSimulator.match(LexerATNSimulator.java:114)
	at org.antlr.v4.runtime.Lexer.nextToken(Lexer.java:141)
	at org.antlr.v4.runtime.BufferedTokenStream.fetch(BufferedTokenStream.java:169)
	at org.antlr.v4.runtime.BufferedTokenStream.sync(BufferedTokenStream.java:152)
	at org.antlr.v4.runtime.BufferedTokenStream.consume(BufferedTokenStream.java:136)
	at org.antlr.v4.runtime.Parser.consume(Parser.java:571)
	at org.antlr.v4.runtime.Parser.match(Parser.java:205)
	at org.tomlj.internal.TomlParser.array(TomlParser.java:3030)
	at org.tomlj.internal.TomlParser.val(TomlParser.java:762)
	at org.tomlj.internal.TomlParser.arrayValue(TomlParser.java:3236)
	at org.tomlj.internal.TomlParser.arrayValues(TomlParser.java:3140)
	at org.tomlj.internal.TomlParser.array(TomlParser.java:3037)
	at org.tomlj.internal.TomlParser.val(TomlParser.java:762)
	at org.tomlj.internal.TomlParser.arrayValue(TomlParser.java:3236)
	... (stack frames truncated)
```
