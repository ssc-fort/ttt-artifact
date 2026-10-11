# 03 — Deeply nested s-expression (loader/DOM recursion, CVE-2024-21634)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Ion/mvn/ion-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow on 1.9.5 (CVE-2024-21634).** A deeply nested Ion s-expression `((( ... )))` recurses on materialization; same root cause, Ion-specific `sexp` topology. Bounded on 1.10.5+.

## 2. The TTT instance
- **Amplifier / traversal:** recursive load/materialize over the nested s-expression container.
- **Trigger:** `IonSystem.getLoader().load(...)` (materialize into the IonValue model).

## 3. The generated input `g(n)`  ✅ GENERATED
S-expression `((( ... 0 ... )))` nested n deep. Present in `input/` for depths 1..20 (valid Ion).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins ion-java:1.9.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../NestedSexpPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
