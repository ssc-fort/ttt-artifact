# commons-jexl3 — 03-nested-arithmetic

- **pov**: `EL/mvn/commons-jexl3/instances/03-nested-arithmetic/pov`
- **timestamp**: 2026-08-12T22:29:16+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jexl.Main`)

## trace

```
input at level 2,018 is 8,073 bytes, generated in 105ms and consumed in 1,547ms
input at level 2,019 started
input at level 2,019 is 8,077 bytes, generated in 105ms and consumed in 1,584ms
input at level 2,020 started
input at level 2,020 is 8,081 bytes, generated in 105ms and consumed in 1,494ms
input at level 2,021 started
input at level 2,021 is 8,085 bytes, generated in 107ms and consumed in 1,510ms
input at level 2,022 started
input at level 2,022 is 8,089 bytes, generated in 107ms and consumed in 1,610ms
input at level 2,023 started
input at level 2,023 is 8,093 bytes, generated in 106ms and consumed in 1,579ms
input at level 2,024 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.apache.commons.jexl3.parser.JJTParserState.clearNodeScope(JJTParserState.java:72)
	at org.apache.commons.jexl3.parser.Parser.ReferenceExpression(Parser.java:5747)
	at org.apache.commons.jexl3.parser.Parser.PrimaryExpression(Parser.java:5774)
	at org.apache.commons.jexl3.parser.Parser.ValueExpression(Parser.java:5889)
	at org.apache.commons.jexl3.parser.Parser.PostfixExpression(Parser.java:4230)
	at org.apache.commons.jexl3.parser.Parser.UnaryExpression(Parser.java:4175)
	at org.apache.commons.jexl3.parser.Parser.MultiplicativeExpression(Parser.java:3743)
	at org.apache.commons.jexl3.parser.Parser.AdditiveExpression(Parser.java:3675)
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
	at org.apache.commons.jexl3.parser.Parser.ValueExpression(Parser.java:5889)
	at org.apache.commons.jexl3.parser.Parser.PostfixExpression(Parser.java:4230)
	at org.apache.commons.jexl3.parser.Parser.UnaryExpression(Parser.java:4175)
	... (stack frames truncated)
```
