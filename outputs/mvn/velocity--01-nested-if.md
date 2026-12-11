# velocity — 01-nested-if

- **pov**: `Templating/mvn/velocity/instances/01-nested-if/pov`
- **timestamp**: 2026-08-12T23:33:23+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.velocity.Main`)

## trace

```
input at level 5,876 is 76,389 bytes, generated in 21ms and consumed in 3,350ms
input at level 5,877 started
input at level 5,877 is 76,402 bytes, generated in 17ms and consumed in 3,563ms
input at level 5,878 started
input at level 5,878 is 76,415 bytes, generated in 21ms and consumed in 3,625ms
input at level 5,879 started
input at level 5,879 is 76,428 bytes, generated in 18ms and consumed in 3,402ms
input at level 5,880 started
input at level 5,880 is 76,441 bytes, generated in 23ms and consumed in 3,187ms
input at level 5,881 started
input at level 5,881 is 76,454 bytes, generated in 23ms and consumed in 3,386ms
input at level 5,882 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at org.apache.velocity.util.ExtProperties.interpolate(ExtProperties.java:224)
	at org.apache.velocity.util.ExtProperties.getString(ExtProperties.java:1100)
	at org.apache.velocity.runtime.RuntimeInstance.getString(RuntimeInstance.java:1817)
	at org.apache.velocity.runtime.RuntimeInstance.getLog(RuntimeInstance.java:1788)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:394)
	at org.apache.velocity.runtime.parser.node.ASTExpression.init(ASTExpression.java:85)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.init(ASTIfStatement.java:87)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.init(ASTIfStatement.java:87)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.init(ASTIfStatement.java:87)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.init(ASTIfStatement.java:87)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTBlock.init(ASTBlock.java:83)
	at org.apache.velocity.runtime.parser.node.SimpleNode.init(SimpleNode.java:400)
	at org.apache.velocity.runtime.parser.node.ASTIfStatement.init(ASTIfStatement.java:87)
	... (stack frames truncated)
```
