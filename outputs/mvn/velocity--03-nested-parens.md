# velocity — 03-nested-parens

- **pov**: `Templating/mvn/velocity/instances/03-nested-parens/pov`
- **timestamp**: 2026-08-12T23:34:00+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.velocity.Main`)

## trace

```
input at level 5,608 is 11,229 bytes, generated in 8ms and consumed in 725ms
input at level 5,609 started
input at level 5,609 is 11,231 bytes, generated in 8ms and consumed in 722ms
input at level 5,610 started
input at level 5,610 is 11,233 bytes, generated in 8ms and consumed in 738ms
input at level 5,611 started
input at level 5,611 is 11,235 bytes, generated in 8ms and consumed in 764ms
input at level 5,612 started
input at level 5,612 is 11,237 bytes, generated in 8ms and consumed in 779ms
input at level 5,613 started
input at level 5,613 is 11,239 bytes, generated in 8ms and consumed in 732ms
input at level 5,614 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.apache.velocity.runtime.parser.StandardParser.PrimaryExpression(StandardParser.java:3818)
	at org.apache.velocity.runtime.parser.StandardParser.UnaryExpression(StandardParser.java:3746)
	at org.apache.velocity.runtime.parser.StandardParser.MultiplicativeExpression(StandardParser.java:3541)
	at org.apache.velocity.runtime.parser.StandardParser.AdditiveExpression(StandardParser.java:3462)
	at org.apache.velocity.runtime.parser.StandardParser.RelationalExpression(StandardParser.java:3325)
	at org.apache.velocity.runtime.parser.StandardParser.EqualityExpression(StandardParser.java:3246)
	at org.apache.velocity.runtime.parser.StandardParser.ConditionalAndExpression(StandardParser.java:3205)
	at org.apache.velocity.runtime.parser.StandardParser.ConditionalOrExpression(StandardParser.java:3150)
	at org.apache.velocity.runtime.parser.StandardParser.Expression(StandardParser.java:3098)
	at org.apache.velocity.runtime.parser.StandardParser.PrimaryExpression(StandardParser.java:3827)
	at org.apache.velocity.runtime.parser.StandardParser.UnaryExpression(StandardParser.java:3746)
	at org.apache.velocity.runtime.parser.StandardParser.MultiplicativeExpression(StandardParser.java:3541)
	at org.apache.velocity.runtime.parser.StandardParser.AdditiveExpression(StandardParser.java:3462)
	at org.apache.velocity.runtime.parser.StandardParser.RelationalExpression(StandardParser.java:3325)
	at org.apache.velocity.runtime.parser.StandardParser.EqualityExpression(StandardParser.java:3246)
	at org.apache.velocity.runtime.parser.StandardParser.ConditionalAndExpression(StandardParser.java:3205)
	at org.apache.velocity.runtime.parser.StandardParser.ConditionalOrExpression(StandardParser.java:3150)
	at org.apache.velocity.runtime.parser.StandardParser.Expression(StandardParser.java:3098)
	at org.apache.velocity.runtime.parser.StandardParser.PrimaryExpression(StandardParser.java:3827)
	at org.apache.velocity.runtime.parser.StandardParser.UnaryExpression(StandardParser.java:3746)
	at org.apache.velocity.runtime.parser.StandardParser.MultiplicativeExpression(StandardParser.java:3541)
	at org.apache.velocity.runtime.parser.StandardParser.AdditiveExpression(StandardParser.java:3462)
	at org.apache.velocity.runtime.parser.StandardParser.RelationalExpression(StandardParser.java:3325)
	at org.apache.velocity.runtime.parser.StandardParser.EqualityExpression(StandardParser.java:3246)
	... (stack frames truncated)
```
