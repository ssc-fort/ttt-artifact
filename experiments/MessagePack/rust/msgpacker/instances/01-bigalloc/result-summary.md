# 01-bigalloc — bigalloc (msgpacker 0.7.2)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/msgpacker` (case `bigalloc`).
> Run `cargo run --release --bin 01-bigalloc`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** ARRAY32 header (dd ff ff ff ff) claiming u32::MAX elements; Vec::with_capacity(len) before checking remaining input.
- **Trigger:** msgpacker 0.7.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~0 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
