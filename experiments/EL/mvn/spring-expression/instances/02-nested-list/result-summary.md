# 02 — nested-list

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/EL/mvn/spring-expression/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (parse).** A deeply nested list literal recurses in the parser.

## 2. The TTT instance
- **Amplifier / traversal:** deeply nested list/array literal -> parser recursion.
- **Trigger:** spring-expression (org.springframework.expression.spel.standard.SpelExpressionParser).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.spel`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.springframework:spring-expression:5.3.39 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedListPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
