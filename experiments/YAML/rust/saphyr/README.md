# experiments/YAML/rust/saphyr — Rust PoV (saphyr 0.4.0)

Rust port of the resource-exhaustion PoVs for `saphyr`, ported from the laughter-scanner study
(`rust/harness/drivers/saphyr`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins saphyr 0.4.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-block/   block -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/YAML/rust/saphyr
cargo run --release --bin pov-01-block
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
