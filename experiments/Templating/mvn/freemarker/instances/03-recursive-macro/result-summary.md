# 03 — recursive-macro

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Templating/mvn/freemarker/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (render).** A self-recursive macro `<@m n=n-1/>` recurses to depth n at render time; FreeMarker sets no default macro-recursion bound.

## 2. The TTT instance
- **Amplifier / traversal:** self-recursive macro -> runtime recursion (no depth bound).
- **Trigger:** freemarker (freemarker.template.Configuration).

## 3. The generated input `g(n)`
Present in `input/` for depths 1..20 (extension `.ftl`).

## 4. Test-harness results
`analysis/{harness.csv,verdict.txt}`. See predicted verdict in §1.

## 5. PoV project structure (this folder)
```
pov/
  pom.xml                          pins org.freemarker:freemarker:2.3.32 + JUnit 5
  src/main/java/.../Main.java       escalating runner (generate/consume; SOF/OOM/timeout)
  src/test/java/.../RecursiveMacroPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
