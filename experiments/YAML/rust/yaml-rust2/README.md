# experiments/YAML/rust/yaml-rust2 — Rust PoV (yaml-rust2 0.13.2)

Rust port of the resource-exhaustion PoVs for `yaml-rust2`, ported from the laughter-scanner study
(`rust/harness/drivers/yaml-rust2`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins yaml-rust2 0.13.2; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-alias/   alias -> out-of-memory
  instances/02-block/   block -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/YAML/rust/yaml-rust2
cargo run --release --bin pov-01-alias
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
