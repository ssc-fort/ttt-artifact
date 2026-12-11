# 01-add — add (minijinja 3.1.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/minijinja` (case `add`).
> Run `cargo run --release --bin 01-add`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** left-deep add `{{ a+a+a+ … a }}` — codegen/const-fold recursion.
- **Trigger:** minijinja 3.1.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~32,775 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
