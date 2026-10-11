# 03 — nested-parens

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Templating/mvn/velocity/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (parse).** Deeply nested parentheses in an `#if(...)` condition recurse in the expression parser.

## 2. The TTT instance
- **Amplifier / traversal:** deeply nested ( ) in a condition -> expression parser recursion.
- **Trigger:** velocity-engine-core (org.apache.velocity.app.VelocityEngine).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.vm`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.apache.velocity:velocity-engine-core:2.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedParensPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
