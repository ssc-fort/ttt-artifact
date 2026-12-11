# freemarker — 03-recursive-macro

- **pov**: `Templating/mvn/freemarker/instances/03-recursive-macro/pov`
- **timestamp**: 2026-08-12T23:27:59+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.freemarker.Main`)

## trace

```
input at level 15,431 is 64 bytes, generated in 0ms and consumed in 1,570ms
input at level 15,432 started
input at level 15,432 is 64 bytes, generated in 0ms and consumed in 1,582ms
input at level 15,433 started
input at level 15,433 is 64 bytes, generated in 0ms and consumed in 1,591ms
input at level 15,434 started
input at level 15,434 is 64 bytes, generated in 0ms and consumed in 1,501ms
input at level 15,435 started
input at level 15,435 is 64 bytes, generated in 0ms and consumed in 1,535ms
input at level 15,436 started
input at level 15,436 is 64 bytes, generated in 0ms and consumed in 1,612ms
input at level 15,437 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at freemarker.core.Environment.setMacroContextLocalsFromArguments(Environment.java:917)
	at freemarker.core.Environment.invokeMacroOrFunctionCommonPart(Environment.java:868)
	at freemarker.core.Environment.invokeMacro(Environment.java:822)
	at freemarker.core.UnifiedCall.accept(UnifiedCall.java:83)
	at freemarker.core.Environment.visit(Environment.java:344)
	at freemarker.core.Environment.visit(Environment.java:386)
	at freemarker.core.Environment.invokeMacroOrFunctionCommonPart(Environment.java:886)
	at freemarker.core.Environment.invokeMacro(Environment.java:822)
	at freemarker.core.UnifiedCall.accept(UnifiedCall.java:83)
	at freemarker.core.Environment.visit(Environment.java:344)
	at freemarker.core.Environment.visit(Environment.java:386)
	at freemarker.core.Environment.invokeMacroOrFunctionCommonPart(Environment.java:886)
	at freemarker.core.Environment.invokeMacro(Environment.java:822)
	at freemarker.core.UnifiedCall.accept(UnifiedCall.java:83)
	at freemarker.core.Environment.visit(Environment.java:344)
	at freemarker.core.Environment.visit(Environment.java:386)
	at freemarker.core.Environment.invokeMacroOrFunctionCommonPart(Environment.java:886)
	at freemarker.core.Environment.invokeMacro(Environment.java:822)
	at freemarker.core.UnifiedCall.accept(UnifiedCall.java:83)
	at freemarker.core.Environment.visit(Environment.java:344)
	at freemarker.core.Environment.visit(Environment.java:386)
	at freemarker.core.Environment.invokeMacroOrFunctionCommonPart(Environment.java:886)
	at freemarker.core.Environment.invokeMacro(Environment.java:822)
	at freemarker.core.UnifiedCall.accept(UnifiedCall.java:83)
	... (stack frames truncated)
```
