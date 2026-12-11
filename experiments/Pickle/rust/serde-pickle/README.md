# experiments/Pickle/rust/serde-pickle — Rust PoV (serde-pickle 1.2.0)

Rust port of the resource-exhaustion PoVs for `serde-pickle`, ported from the laughter-scanner study
(`rust/harness/drivers/serde-pickle`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins serde-pickle 1.2.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-serde/   serde -> stack overflow (StackOverflow analog)
  instances/02-value/   value -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Pickle/rust/serde-pickle
cargo run --release --bin pov-01-serde
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
