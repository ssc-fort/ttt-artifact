# spring-expression — 01-nested-parens

- **pov**: `EL/mvn/spring-expression/instances/01-nested-parens/pov`
- **timestamp**: 2026-08-12T22:36:54+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.spel.Main`)

## trace

```
input at level 217,521 started
input at level 217,522 started
input at level 217,523 started
input at level 217,524 started
input at level 217,525 started
input at level 217,526 started
input at level 217,527 started
input at level 217,528 started
input at level 217,529 started
input at level 217,530 started
input at level 217,531 started
input at level 217,532 started
...
timeout reached
reached level 217526
--- other exception stacktrace started here --- 
at input level 5000 (consumption)
org.springframework.expression.spel.SpelEvaluationException: EL1079E: SpEL expression is too long, exceeding the threshold of '10,000' characters
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.checkExpressionLength(InternalSpelExpressionParser.java:160)
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.doParseExpression(InternalSpelExpressionParser.java:133)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:64)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:35)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:63)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:52)
	at io.github.ssc_fort.pov.spel.Main.consume(Main.java:136)
	at io.github.ssc_fort.pov.spel.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: org.springframework.expression.spel.SpelEvaluationException first seen at level 5000 (consumption); earlier level(s) consumed cleanly
```
