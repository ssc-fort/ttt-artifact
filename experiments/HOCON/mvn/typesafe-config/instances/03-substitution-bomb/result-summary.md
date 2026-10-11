# 03 — substitution-bomb

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/HOCON/mvn/typesafe-config/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: SUPER-LINEAR / exponential — the strong candidate.** `a(k)=${a(k-1)}${a(k-1)}` makes `resolve()` expand the value to 2^n copies while the document stays O(n).

## 2. The TTT instance
- **Amplifier / traversal:** self-referential substitutions -> exponential resolve (billion-laughs).
- **Trigger:** config (com.typesafe.config.ConfigFactory).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.conf`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.typesafe:config:1.4.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../SubstitutionBombPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
