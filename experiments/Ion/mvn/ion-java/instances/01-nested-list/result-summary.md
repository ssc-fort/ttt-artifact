# 01 — Deeply nested list (loader/DOM recursion, CVE-2024-21634)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Ion/mvn/ion-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow on 1.9.5 (CVE-2024-21634).** A deeply nested list `[[[...]]]` recurses when materialized into the `IonValue` model; ion-java < 1.10.5 overflows the stack. The 1.10.5 fix bounds it, so a patched version rejects/handles it quickly (discriminator).

## 2. The TTT instance
- **Amplifier / traversal:** recursive load/materialize over the nested list container.
- **Trigger:** `IonSystem.getLoader().load(...)` (materialize into the IonValue model).

## 3. The generated input `g(n)`  ✅ GENERATED
List `[[[ ... 0 ... ]]]` nested n deep. Present in `input/` for depths 1..20 (valid Ion).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins ion-java:1.9.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedListPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
