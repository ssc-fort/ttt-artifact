# tomlj — 02-nested-inline-table

- **pov**: `TOML/mvn/tomlj/instances/02-nested-inline-table/pov`
- **timestamp**: 2026-08-12T23:25:51+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.toml.Main`)

## trace

```
input at level 944 is 56,645 bytes, generated in 28ms and consumed in 4,684ms
input at level 945 started
input at level 945 is 56,705 bytes, generated in 31ms and consumed in 4,613ms
input at level 946 started
input at level 946 is 56,765 bytes, generated in 34ms and consumed in 4,476ms
input at level 947 started
input at level 947 is 56,825 bytes, generated in 28ms and consumed in 4,618ms
input at level 948 started
input at level 948 is 56,885 bytes, generated in 30ms and consumed in 4,604ms
input at level 949 started
input at level 949 is 56,945 bytes, generated in 28ms and consumed in 4,396ms
input at level 950 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at java.base/java.lang.String.<init>(String.java:522)
	at org.antlr.v4.runtime.CodePointCharStream$CodePoint8BitCharStream.getText(CodePointCharStream.java:160)
	at org.antlr.v4.runtime.CommonToken.getText(CommonToken.java:170)
	at org.antlr.v4.runtime.tree.TerminalNodeImpl.getText(TerminalNodeImpl.java:54)
	at org.antlr.v4.runtime.RuleContext.getText(RuleContext.java:135)
	at org.tomlj.KeyVisitor.visitUnquotedKey(KeyVisitor.java:32)
	at org.tomlj.KeyVisitor.visitUnquotedKey(KeyVisitor.java:21)
	at org.tomlj.internal.TomlParser$UnquotedKeyContext.accept(TomlParser.java:576)
	at org.antlr.v4.runtime.tree.AbstractParseTreeVisitor.visitChildren(AbstractParseTreeVisitor.java:46)
	at org.tomlj.internal.TomlParserBaseVisitor.visitSimpleKey(TomlParserBaseVisitor.java:58)
	at org.tomlj.internal.TomlParser$SimpleKeyContext.accept(TomlParser.java:517)
	at org.antlr.v4.runtime.tree.AbstractParseTreeVisitor.visitChildren(AbstractParseTreeVisitor.java:46)
	at org.tomlj.internal.TomlParserBaseVisitor.visitKey(TomlParserBaseVisitor.java:51)
	at org.tomlj.internal.TomlParser$KeyContext.accept(TomlParser.java:452)
	at org.tomlj.InlineTableVisitor.visitKeyval(InlineTableVisitor.java:39)
	at org.tomlj.InlineTableVisitor.visitKeyval(InlineTableVisitor.java:22)
	at org.tomlj.internal.TomlParser$KeyvalContext.accept(TomlParser.java:396)
	at org.antlr.v4.runtime.tree.AbstractParseTreeVisitor.visitChildren(AbstractParseTreeVisitor.java:46)
	at org.tomlj.internal.TomlParserBaseVisitor.visitInlineTableValues(TomlParserBaseVisitor.java:415)
	at org.tomlj.internal.TomlParser$InlineTableValuesContext.accept(TomlParser.java:3459)
	at org.tomlj.ValueVisitor.visitInlineTable(ValueVisitor.java:152)
	at org.tomlj.internal.TomlParser$InlineTableContext.accept(TomlParser.java:3394)
	at org.antlr.v4.runtime.tree.AbstractParseTreeVisitor.visitChildren(AbstractParseTreeVisitor.java:46)
	at org.tomlj.internal.TomlParserBaseVisitor.visitVal(TomlParserBaseVisitor.java:79)
	... (stack frames truncated)
```
