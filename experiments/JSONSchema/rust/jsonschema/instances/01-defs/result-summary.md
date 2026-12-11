# 01-defs — defs (jsonschema 0.63.1)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/jsonschema` (case `defs`).
> Run `cargo run --release --bin 01-defs`.

## 1. Is this a DoS vulnerability?
Observed: **time blowout (super-linear)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** flat `$defs` chain d0->d1->…->d(n-1), root `$ref`-ing d0 — one call chain per hop.
- **Trigger:** jsonschema 0.63.1 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~131,072 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
