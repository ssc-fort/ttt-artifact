# 03-subst — subst (hocon 0.9.0)

> Rust PoV ported from `laughter-scanner/rust/harness/drivers/hocon` (case `subst`).
> Run `cargo run --release --bin 03-subst`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path, so an escalating payload drives
the parser past its resource limit.

## 2. The instance
- **Amplifier:** exponential substitution a0=x, a1=${a0}${a0}, … — each resolved subst deep-cloned (billion laughs).
- **Trigger:** hocon 0.9.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~231 bytes.

## 3. The generated input `g(n)`
`generate(n)` scales the nesting/size with `n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncaught abort (stack overflow / allocation failure) or `timeout reached` (watchdog).
