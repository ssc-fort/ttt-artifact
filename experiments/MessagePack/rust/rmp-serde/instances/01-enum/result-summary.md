# 01-enum — enum (rmp-serde 1.3.1)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/rmp-serde` (case `enum`).
> Run `cargo run --release --bin 01-enum`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** recursive enum E{A(Box<E>),B} nested via fixmap-of-one {"A":...}; deserialize_enum never touches the 1024-deep depth budget.
- **Trigger:** rmp-serde 1.3.1 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~98,306 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
