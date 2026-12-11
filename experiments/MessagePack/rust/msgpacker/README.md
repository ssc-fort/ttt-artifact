# experiments/MessagePack/rust/msgpacker — Rust PoV (msgpacker 0.7.2)

Rust port of the resource-exhaustion PoVs for `msgpacker`, ported from the laughter-scanner study
(`rust/harness/drivers/msgpacker`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins msgpacker 0.7.2; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-bigalloc/   bigalloc -> out-of-memory
  instances/02-nest/   nest -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/MessagePack/rust/msgpacker
cargo run --release --bin pov-01-bigalloc
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
