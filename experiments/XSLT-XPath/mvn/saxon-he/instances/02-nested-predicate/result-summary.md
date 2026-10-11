# 02 — nested-predicate

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/XSLT-XPath/mvn/saxon-he/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (compile).** Deeply nested predicates `a[a[a[1]]]` recurse in the XPath parser.

## 2. The TTT instance
- **Amplifier / traversal:** deeply nested predicates a[a[...]] -> XPath parser recursion.
- **Trigger:** Saxon-HE (net.sf.saxon.s9api.Processor).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.xpath`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins net.sf.saxon:Saxon-HE:12.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedPredicatePoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
