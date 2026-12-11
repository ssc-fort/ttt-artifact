# 02-nest — nest (msgpacker 0.7.2)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/msgpacker` (case `nest`).
> Run `cargo run --release --bin 02-nest`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** n nested one-element fixarrays (0x91 ... 0xc0) via serde IgnoredAny; MsgpackDeserializer has no depth counter.
- **Trigger:** msgpacker 0.7.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~65,537 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
