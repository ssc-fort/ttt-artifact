# 04 — recursive-macro

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Templating/mvn/velocity/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator
> never crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat,
> small per-level times — not the exploding growth of a real time-DoS.

## 1. Is this a DoS vulnerability?
**Predicted: bounded (discriminator).** Velocity caps macro recursion via `velocimacro.max.depth` (default 20), so a self-recursive `#macro` is rejected instead of overflowing.

## 2. The TTT instance
- **Amplifier / traversal:** self-recursive #macro -> velocimacro.max.depth cap (discriminator).
- **Trigger:** velocity-engine-core (org.apache.velocity.app.VelocityEngine).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.vm`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.apache.velocity:velocity-engine-core:2.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../RecursiveMacroPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
