# 01-addchain — addchain (sxd-xpath 0.4.2)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/sxd-xpath` (case `addchain`).
> Run `cargo run --release --bin 01-addchain`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** left-assoc chain `1+1+1+ …` — left-nested Math tree's recursive Drop descends it.
- **Trigger:** sxd-xpath 0.4.2 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~262,145 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
