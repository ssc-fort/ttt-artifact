# 01-serde — serde (serde-pickle 1.2.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/serde-pickle` (case `serde`).
> Run `cargo run --release --bin 01-serde`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** N + TUPLE1*n + STOP; from_slice into Value walks the tree recursively (serde Deserializer) with no depth limit.
- **Trigger:** serde-pickle 1.2.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~8,194 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
