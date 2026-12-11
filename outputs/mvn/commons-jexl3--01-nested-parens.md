# commons-jexl3 — 01-nested-parens

- **pov**: `EL/mvn/commons-jexl3/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-12T22:29:10+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jexl.Main`)

## trace

```
input at level 1,984 is 3,969 bytes, generated in 3ms and consumed in 582ms
input at level 1,985 started
input at level 1,985 is 3,971 bytes, generated in 3ms and consumed in 604ms
input at level 1,986 started
input at level 1,986 is 3,973 bytes, generated in 3ms and consumed in 611ms
input at level 1,987 started
input at level 1,987 is 3,975 bytes, generated in 3ms and consumed in 606ms
input at level 1,988 started
input at level 1,988 is 3,977 bytes, generated in 3ms and consumed in 720ms
input at level 1,989 started
input at level 1,989 is 3,979 bytes, generated in 3ms and consumed in 622ms
input at level 1,990 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.apache.commons.jexl3.parser.NumberParser.assignNatural(NumberParser.java:113)
	at org.apache.commons.jexl3.parser.NumberParser.assignNatural(NumberParser.java:155)
	at org.apache.commons.jexl3.parser.ASTNumberLiteral.setNatural(ASTNumberLiteral.java:63)
	at org.apache.commons.jexl3.parser.Parser.IntegerLiteral(Parser.java:4466)
	at org.apache.commons.jexl3.parser.Parser.Literal(Parser.java:4323)
	at org.apache.commons.jexl3.parser.Parser.PrimaryExpression(Parser.java:5807)
	at org.apache.commons.jexl3.parser.Parser.ValueExpression(Parser.java:5889)
	at org.apache.commons.jexl3.parser.Parser.PostfixExpression(Parser.java:4230)
	at org.apache.commons.jexl3.parser.Parser.UnaryExpression(Parser.java:4175)
	at org.apache.commons.jexl3.parser.Parser.MultiplicativeExpression(Parser.java:3743)
	at org.apache.commons.jexl3.parser.Parser.AdditiveExpression(Parser.java:3659)
	at org.apache.commons.jexl3.parser.Parser.ShiftExpression(Parser.java:3541)
	at org.apache.commons.jexl3.parser.Parser.RelationalExpression(Parser.java:3065)
	at org.apache.commons.jexl3.parser.Parser.EqualityExpression(Parser.java:2856)
	at org.apache.commons.jexl3.parser.Parser.AndExpression(Parser.java:2814)
	at org.apache.commons.jexl3.parser.Parser.ExclusiveOrExpression(Parser.java:2772)
	at org.apache.commons.jexl3.parser.Parser.InclusiveOrExpression(Parser.java:2730)
	at org.apache.commons.jexl3.parser.Parser.ConditionalAndExpression(Parser.java:2682)
	at org.apache.commons.jexl3.parser.Parser.ConditionalOrExpression(Parser.java:2628)
	at org.apache.commons.jexl3.parser.Parser.ConditionalExpression(Parser.java:2505)
	at org.apache.commons.jexl3.parser.Parser.AssignmentExpression(Parser.java:2080)
	at org.apache.commons.jexl3.parser.Parser.Expression(Parser.java:2076)
	at org.apache.commons.jexl3.parser.Parser.ReferenceExpression(Parser.java:5720)
	at org.apache.commons.jexl3.parser.Parser.PrimaryExpression(Parser.java:5774)
	... (stack frames truncated)
```
