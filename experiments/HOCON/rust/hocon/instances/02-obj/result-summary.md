# 02-obj — obj (hocon 0.9.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/hocon` (case `obj`).
> Run `cargo run --release --bin 02-obj`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** nested objects `a={a={a= … 1 …}}` — key_value->hash, no depth limit.
- **Trigger:** hocon 0.9.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~8,195 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
