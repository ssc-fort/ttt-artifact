# velocity — 02-nested-foreach

- **pov**: `Templating/mvn/velocity/instances/02-nested-foreach/pov`
- **timestamp**: 2026-08-12T23:33:35+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.velocity.Main`)

## trace

```
input at level 5,363 is 123,350 bytes, generated in 24ms and consumed in 8,644ms
input at level 5,364 started
input at level 5,364 is 123,373 bytes, generated in 17ms and consumed in 8,844ms
input at level 5,365 started
input at level 5,365 is 123,396 bytes, generated in 18ms and consumed in 12,702ms
input at level 5,366 started
input at level 5,366 is 123,419 bytes, generated in 21ms and consumed in 8,665ms
input at level 5,367 started
input at level 5,367 is 123,442 bytes, generated in 18ms and consumed in 8,930ms
input at level 5,368 started
input at level 5,368 is 123,465 bytes, generated in 23ms and consumed in 8,714ms
input at level 5,369 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.apache.velocity.util.ExtProperties.interpolate(ExtProperties.java:224)
	at org.apache.velocity.util.ExtProperties.getString(ExtProperties.java:1100)
	at org.apache.velocity.runtime.RuntimeInstance.getString(RuntimeInstance.java:1817)
	at org.apache.velocity.runtime.RuntimeInstance.getLog(RuntimeInstance.java:1788)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:394)
	at org.apache.velocity.runtime.parser.node.ASTReference.init(ASTReference.java:158)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTDirective.init(ASTDirective.java:110)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTDirective.init(ASTDirective.java:110)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTDirective.init(ASTDirective.java:110)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTDirective.init(ASTDirective.java:110)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTDirective.init(ASTDirective.java:110)
	... (stack frames truncated)
```
