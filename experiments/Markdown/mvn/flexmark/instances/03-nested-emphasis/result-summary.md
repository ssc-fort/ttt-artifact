# 03 — nested-emphasis

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Markdown/mvn/flexmark/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: super-linear (parse).** A long run of `*` emphasis delimiters stresses delimiter-stack matching.

## 2. The TTT instance
- **Amplifier / traversal:** many emphasis delimiters -> delimiter-stack processing (quadratic).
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
  src/test/java/.../NestedEmphasisPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
