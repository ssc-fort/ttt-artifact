# 02 — Deeply nested map (MapSerializer recursion)

> **Status: PoV GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Kryo/mvn/kryo/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow on read.** A nested `HashMap` (`{k:{k:{...}}}`) drives `MapSerializer.read` to recurse per level → stack overflow. Same class as 01, map topology.

## 2. The TTT instance
- **Amplifier / traversal:** recursive `MapSerializer.read` over the nested map.
- **Trigger:** `Kryo.readClassAndObject` (deserialize).

## 3. The generated input `g(n)`  ✅ GENERATED
nested `HashMap`, `NEST_STEP`×depth levels deep. Binary — produced at runtime (see `input/README.md`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins kryo:5.6.2 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedMapPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
