# 01 — Deeply nested collection (CollectionSerializer recursion)

> **Status: PoV GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Kryo/mvn/kryo/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow on read.** A nested `ArrayList` (list-in-list) is O(n) bytes, but Kryo's `CollectionSerializer.read` recurses one stack frame per level; a deep payload overflows the stack. Kryo is explicitly not safe for untrusted data and applies no depth bound by default.

## 2. The TTT instance
- **Amplifier / traversal:** recursive `CollectionSerializer.read` over the nested list.
- **Trigger:** `Kryo.readClassAndObject` (deserialize).

## 3. The generated input `g(n)`  ✅ GENERATED
nested `ArrayList`, `NEST_STEP`×depth levels deep. Binary — produced at runtime by `Main.generate` / `KryoGenerators` (see `input/README.md`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins kryo:5.6.2 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedCollectionPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
