# experiments/Regex/rust/fancy-regex — Rust PoV (fancy-regex 0.20.2)

Rust port of the resource-exhaustion PoVs for `fancy-regex`, ported from the laughter-scanner study
(`rust/harness/drivers/fancy-regex`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins fancy-regex 0.20.2; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-progsize/   progsize -> out-of-memory
```

## Run one PoV
```
cd experiments/Regex/rust/fancy-regex
cargo run --release --bin pov-01-progsize
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
