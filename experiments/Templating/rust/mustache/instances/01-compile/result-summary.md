# 01-compile — compile (mustache 0.9.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/mustache` (case `compile`).
> Run `cargo run --release --bin 01-compile`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** nested sections `{{#a}} … {{/a}}` — parser O(n^2) source copy.
- **Trigger:** mustache 0.9.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~196,609 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
