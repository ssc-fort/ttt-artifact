# experiments/ASN1/rust/rasn — Rust PoV (rasn 0.30.0)

Rust port of the resource-exhaustion PoVs for `rasn`, ported from the laughter-scanner study
(`rust/harness/drivers/rasn`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins rasn 0.30.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-xer/   xer -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/ASN1/rust/rasn
cargo run --release --bin pov-01-xer
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
