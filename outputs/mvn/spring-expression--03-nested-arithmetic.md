# spring-expression — 03-nested-arithmetic

- **pov**: `EL/mvn/spring-expression/instances/03-nested-arithmetic/pov`
- **timestamp**: 2026-08-12T22:38:58+1200
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.spel.Main`)

## trace

```
input at level 19,784 started
input at level 19,785 started
input at level 19,786 started
input at level 19,787 started
input at level 19,788 started
input at level 19,789 started
input at level 19,790 started
input at level 19,791 started
input at level 19,792 started
input at level 19,793 started
input at level 19,794 started
input at level 19,795 started
...
timeout reached
reached level 19795
--- other exception stacktrace started here --- 
at input level 2500 (consumption)
org.springframework.expression.spel.SpelEvaluationException: EL1079E: SpEL expression is too long, exceeding the threshold of '10,000' characters
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.checkExpressionLength(InternalSpelExpressionParser.java:160)
	at org.springframework.expression.spel.standard.InternalSpelExpressionParser.doParseExpression(InternalSpelExpressionParser.java:133)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:64)
	at org.springframework.expression.spel.standard.SpelExpressionParser.doParseExpression(SpelExpressionParser.java:35)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:63)
	at org.springframework.expression.common.TemplateAwareExpressionParser.parseExpression(TemplateAwareExpressionParser.java:52)
	at io.github.ssc_fort.pov.spel.Main.consume(Main.java:132)
	at io.github.ssc_fort.pov.spel.Main.main(Main.java:99)
--- other exception stacktrace ends here --- 
note: org.springframework.expression.spel.SpelEvaluationException first seen at level 2500 (consumption); earlier level(s) consumed cleanly
```
