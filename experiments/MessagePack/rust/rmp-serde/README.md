# experiments/MessagePack/rust/rmp-serde — Rust PoV (rmp-serde 1.3.1)

Rust port of the resource-exhaustion PoVs for `rmp-serde`, ported from the laughter-scanner study
(`rust/harness/drivers/rmp-serde`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins rmp-serde 1.3.1; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-enum/   enum -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/MessagePack/rust/rmp-serde
cargo run --release --bin pov-01-enum
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
