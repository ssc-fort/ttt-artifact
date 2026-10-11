# 04 — flat-arithmetic

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/EL/mvn/commons-jexl3/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator
> never crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat,
> small per-level times — not the exploding growth of a real time-DoS.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** Flat `1+1+...+1` is parsed left-associatively in a loop — linear, not a DoS. Isolates depth as the amplifier.

## 2. The TTT instance
- **Amplifier / traversal:** flat left-associative arithmetic -> iterative (discriminator).
- **Trigger:** commons-jexl3 (org.apache.commons.jexl3.JexlBuilder).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.jexl`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.apache.commons:commons-jexl3:3.3 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../FlatArithmeticPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
