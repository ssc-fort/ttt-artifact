# 04 — Fragment cycle (validator cycle detection)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/GraphQL/mvn/graphql-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: bounded (NoFragmentCycles).** Fragment cycles are spec-forbidden; a correct validator detects and rejects quickly — a discriminator, like the POI OLE2/OPC cycles.

## 2. The TTT instance
- **Amplifier / traversal:** NoFragmentCycles validation over the fragment graph.
- **Trigger:** `GraphQL.execute` (graphql-java).

## 3. The generated input `g(n)`  ✅ GENERATED
Fragments `F1->F2->...->Fn->F1` (cycle), query spreads `F1`. Present in `input/` for depths 1..20 (valid GraphQL).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins graphql-java:21.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../FragmentCyclePoVTest.java   inlines g(n) + bounded runner; passes IFF super-linear
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
