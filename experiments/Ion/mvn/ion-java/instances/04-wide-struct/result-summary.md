# 04 — Wide struct (width, not depth)

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Ion/mvn/ion-java/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** A wide, non-nested struct `{f0:0,f1:0, ... }`
loads in time linear in its size — there is no nested recursion, so it does **not** trigger the
CVE-2024-21634 stack recursion. Included as the negative contrast to 01–03: *depth* is fatal,
*width* is not.

> Note: the standalone `Main` escalates forever looking for a crash; since a wide struct never
> StackOverflows/OOMs, the run ends via the 60s watchdog (`timeout reached`) with **flat, small
> per-level times** — i.e. no super-linear growth, unlike a real time-DoS. The PoV `test` asserts
> the negative directly (a 200k-field struct loads under the cap).

## 2. The TTT instance
- **Amplifier / traversal:** none — a single flat struct; field parsing is linear in width.
- **Trigger:** `IonSystem.getLoader().load(...)` (materialize into the IonValue model).

## 3. The generated input `g(n)`  ✅ GENERATED
Struct `{f0:0,f1:0, ... ,f(n-1):0}` with n fields. Present in `input/` for widths 1..20 (valid Ion).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. Expected: LINEAR (not super-linear).

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins ion-java:1.9.5 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../WideStructPoVTest.java   asserts the negative: a wide struct loads fast
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
