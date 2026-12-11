# 02-subexpr — subexpr (handlebars 6.4.4)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/handlebars` (case `subexpr`).
> Run `cargo run --release --bin 02-subexpr`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** nested subexpressions `{{f (f (f … x))}}` — parse recursion, no depth limit.
- **Trigger:** handlebars 6.4.4 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~16,391 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
