# 04 — wide-paragraphs

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Markdown/mvn/flexmark/run.sh`; result in `analysis/verdict.txt`.

> Note: the standalone `Main` escalates forever looking for a crash; a discriminator
> never crashes, so the run ends via the 60s watchdog (`timeout reached`) with flat,
> small per-level times — not the exploding growth of a real time-DoS.

## 1. Is this a DoS vulnerability?
**Predicted: bounded / linear (discriminator).** Many blank-line-separated paragraphs parse in linear time.

## 2. The TTT instance
- **Amplifier / traversal:** many flat paragraphs -> width, not depth (discriminator).
- **Trigger:** flexmark (com.vladsch.flexmark.parser.Parser).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (`.md`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins com.vladsch.flexmark:flexmark:0.64.8 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../WideParagraphsPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
