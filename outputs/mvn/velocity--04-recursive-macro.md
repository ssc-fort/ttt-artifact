# velocity — 04-recursive-macro

- **pov**: `Templating/mvn/velocity/instances/04-recursive-macro/pov`
- **timestamp**: 2026-10-06T13:24:34+1300
- **result**: timeout
- **runner**: java (`io.github.ssc_fort.pov.velocity.Main`)

## trace

```
input at level 1,859,056 started
input at level 1,859,057 started
input at level 1,859,058 started
input at level 1,859,059 started
input at level 1,859,060 started
input at level 1,859,061 started
input at level 1,859,062 started
input at level 1,859,063 started
input at level 1,859,064 started
input at level 1,859,065 started
input at level 1,859,066 started
input at level 1,859,067 started
...
timeout reached
reached level 1858960
--- other exception stacktrace started here --- 
input at level 1,858,970 started
input at level 1,858,971 started
at input level 20 (consumption)
org.apache.velocity.exception.MacroOverflowException: Max calling depth of 20 was exceeded in macro 'm' with Call Stack:m->m->m->m->m->m->m->m->m->m->m->m->m->m->m->m->m->m->m->m at t[line 1, column 13]
	at org.apache.velocity.runtime.directive.VelocimacroProxy.checkDepth(VelocimacroProxy.java:345)
	at org.apache.velocity.runtime.directive.VelocimacroProxy.render(VelocimacroProxy.java:209)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:331)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:261)
	at org.apache.velocity.runtime.parser.node.ASTDirective.render(ASTDirective.java:304)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.render(ASTIfStatement.java:171)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.directive.VelocimacroProxy.render(VelocimacroProxy.java:217)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:331)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:261)
	at org.apache.velocity.runtime.parser.node.ASTDirective.render(ASTDirective.java:304)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.render(ASTIfStatement.java:171)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.directive.VelocimacroProxy.render(VelocimacroProxy.java:217)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:331)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:261)
	at org.apache.velocity.runtime.parser.node.ASTDirective.render(ASTDirective.java:304)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.render(ASTIfStatement.java:171)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.directive.VelocimacroProxy.render(VelocimacroProxy.java:217)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:331)
	at org.apache.velocity.runtime.directive.RuntimeMacro.render(RuntimeMacro.java:261)
	at org.apache.velocity.runtime.parser.node.ASTDirective.render(ASTDirective.java:304)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.render(ASTIfStatement.java:171)
	at org.apache.velocity.runtime.parser.node.ASTBlock.render(ASTBlock.java:147)
	at org.apache.velocity.runtime.directive.VelocimacroProxy.render(VelocimacroProxy.java:217)
	... 122 more frame(s)
--- other exception stacktrace ends here --- 
note: org.apache.velocity.exception.MacroOverflowException first seen at level 20 (consumption); earlier level(s) consumed cleanly
```
