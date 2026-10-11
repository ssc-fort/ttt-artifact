# 04 — SerialDoS HashSet bomb (recursive hashCode)

> **Status: PoV GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Kryo/mvn/kryo/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: SUPER-LINEAR / exponential — the strong candidate.** The paper's SerialDoS many-to-many `HashSet` graph (Listing 1.1): tiny input, but `HashSet.hashCode()` recurses over elements, doing work exponential in depth. Kryo reconstructs the graph and re-inserts fully-populated child sets, driving that recursive hashCode → the 60s watchdog eventually fires (or OOM).

## 2. The TTT instance
- **Amplifier / traversal:** recursive `HashSet.hashCode()` during Kryo's set reconstruction (`add`).
- **Trigger:** `Kryo.readClassAndObject` (deserialize) — a new Trigger for the paper's motivating example.

## 3. The generated input `g(n)`  ✅ GENERATED
SerialDoS bomb of depth n (many-to-many nested `HashSet`). Binary — produced at runtime (see `input/README.md`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins kryo:5.6.2 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../HashSetBombPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
