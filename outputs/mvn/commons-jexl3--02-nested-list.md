# commons-jexl3 — 02-nested-list

- **pov**: `EL/mvn/commons-jexl3/instances/02-nested-list/pov`
- **timestamp**: 2026-08-12T22:29:13+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.jexl.Main`)

## trace

```
input at level 2,362 started
input at level 2,363 started
input at level 2,364 started
input at level 2,365 started
input at level 2,366 started
input at level 2,367 started
input at level 2,368 started
input at level 2,369 started
input at level 2,370 started
input at level 2,371 started
input at level 2,372 started
input at level 2,373 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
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
	at org.apache.commons.jexl3.parser.Parser.ArrayLiteral(Parser.java:4626)
	at org.apache.commons.jexl3.parser.Parser.PrimaryExpression(Parser.java:5784)
	at org.apache.commons.jexl3.parser.Parser.ValueExpression(Parser.java:5889)
	... (stack frames truncated)
--- other exception stacktrace started here --- 
at input level 256 (consumption)
java.lang.IllegalArgumentException
	at java.base/java.lang.reflect.Array.newArray(Native Method)
	at java.base/java.lang.reflect.Array.newInstance(Array.java:78)
	at org.apache.commons.jexl3.internal.ArrayBuilder.create(ArrayBuilder.java:148)
	at org.apache.commons.jexl3.internal.Interpreter.visit(Interpreter.java:1094)
	at org.apache.commons.jexl3.parser.ASTArrayLiteral.jjtAccept(ASTArrayLiteral.java:34)
	at org.apache.commons.jexl3.internal.Interpreter.runScript(Interpreter.java:1512)
	at org.apache.commons.jexl3.internal.Interpreter.visit(Interpreter.java:1501)
	at org.apache.commons.jexl3.parser.ASTJexlScript.jjtAccept(ASTJexlScript.java:149)
	at org.apache.commons.jexl3.internal.Interpreter.interpret(Interpreter.java:781)
	at org.apache.commons.jexl3.internal.Script.execute(Script.java:255)
	at org.apache.commons.jexl3.internal.Script.evaluate(Script.java:247)
	at io.github.ssc_fort.pov.jexl.Main.consume(Main.java:137)
	at io.github.ssc_fort.pov.jexl.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
```
