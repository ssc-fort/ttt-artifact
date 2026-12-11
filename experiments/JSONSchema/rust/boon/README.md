# experiments/JSONSchema/rust/boon — Rust PoV (boon 0.6.1)

Rust port of the resource-exhaustion PoVs for `boon`, ported from the laughter-scanner study
(`rust/harness/drivers/boon`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins boon 0.6.1; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-defs/   defs -> stack overflow (StackOverflow analog)
  instances/02-instance/   instance -> stack overflow (StackOverflow analog)
  instances/03-refptr/   refptr -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/JSONSchema/rust/boon
cargo run --release --bin pov-01-defs
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
