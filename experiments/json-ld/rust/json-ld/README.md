# experiments/json-ld/rust/json-ld — Rust PoV (json-ld 0.23.0)

Rust port of the resource-exhaustion PoVs for `json-ld`, ported from the laughter-scanner study
(`rust/harness/drivers/json-ld`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins json-ld 0.23.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-array/   array -> stack overflow (StackOverflow analog)
  instances/02-graph/   graph -> stack overflow (StackOverflow analog)
  instances/03-node/   node -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/json-ld/rust/json-ld
cargo run --release --bin pov-01-array
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
