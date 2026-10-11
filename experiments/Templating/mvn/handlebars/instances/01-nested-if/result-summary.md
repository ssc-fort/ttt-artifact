# 01 — nested-if

> **Status: input GENERATED (see input/); DoS verdict PREDICTED (confirm on a run).** Run
> `experiments/Templating/mvn/handlebars/run.sh`; result in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?
**Predicted: StackOverflow (compile).** Deeply nested `{{#if a}}...{{/if}}` blocks recurse in the Handlebars parser at `compileInline`.

## 2. The TTT instance
- **Amplifier / traversal:** deeply nested {{#if}} -> template parser recursion.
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
  src/test/java/.../NestedIfPoVTest.java   inlines g(n) + bounded runner; passes IFF processing blows up
```
`cd pov && mvn -q test`   (or `mvn -q compile exec:java` to run Main).
