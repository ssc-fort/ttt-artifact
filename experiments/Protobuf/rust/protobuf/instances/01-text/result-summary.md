# 01-text — text (protobuf 3.7.2)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/protobuf` (case `text`).
> Run `cargo run --release --bin 01-text`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** text format `list_value { values { ` repeated n times (Value/ListValue recursion); text parser has no depth limit.
- **Trigger:** protobuf 3.7.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~45,056 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
