# experiments/TOML/rust/basic-toml — Rust PoV (basic-toml 0.1.10)

Rust port of the resource-exhaustion PoVs for `basic-toml`, ported from the laughter-scanner study
(`rust/harness/drivers/basic-toml`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins basic-toml 0.1.10; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nested-array/   arr -> stack overflow (StackOverflow analog)
  instances/02-nested-inline-table/   tbl -> stack overflow (StackOverflow analog)
  instances/03-dotted-key/   dotted -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/TOML/rust/basic-toml
cargo run --release --bin pov-01-nested-array
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
