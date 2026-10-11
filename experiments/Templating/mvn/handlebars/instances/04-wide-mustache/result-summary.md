# 04 — wide-mustache

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Templating/mvn/handlebars/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator
> never crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat,
> small per-level times — not the exploding growth of a real time-DoS.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** Many flat `{{a}}` mustaches compile in linear time — width is not a DoS.

## 2. The TTT instance
- **Amplifier / traversal:** many flat {{a}} -> width, not depth (discriminator).
- **Trigger:** handlebars (com.github.jknack.handlebars.Handlebars).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.hbs`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.github.jknack:handlebars:4.3.1 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../WideMustachePoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
