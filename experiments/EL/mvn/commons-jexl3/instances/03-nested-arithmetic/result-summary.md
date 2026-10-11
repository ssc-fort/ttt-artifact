# 03 — nested-arithmetic

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/EL/mvn/commons-jexl3/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (parse).** Right-nested arithmetic `(1+(1+(1+0)))` recurses in the parser.

## 2. The TTT instance
- **Amplifier / traversal:** right-nested arithmetic -> parser recursion.
- **Trigger:** commons-jexl3 (org.apache.commons.jexl3.JexlBuilder).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.jexl`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.apache.commons:commons-jexl3:3.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedArithmeticPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
