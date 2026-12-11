# 02-render — render (mustache 0.9.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/mustache` (case `render`).
> Run `cargo run --release --bin 02-render`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** nested inverted `{{^a}} … {{/a}}` rendered with empty data — render recursion per level.
- **Trigger:** mustache 0.9.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~196,609 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
