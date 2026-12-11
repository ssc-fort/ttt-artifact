# experiments/EL/rust/evalexpr — Rust PoV (evalexpr 14.0.0)

Rust port of the resource-exhaustion PoVs for `evalexpr`, ported from the laughter-scanner study
(`rust/harness/drivers/evalexpr`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins evalexpr 14.0.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-parens/   parens -> stack overflow (StackOverflow analog)
  instances/02-pow/   pow -> stack overflow (StackOverflow analog)
  instances/03-unary/   unary -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/EL/rust/evalexpr
cargo run --release --bin pov-01-parens
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
