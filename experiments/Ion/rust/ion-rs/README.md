# experiments/Ion/rust/ion-rs — Rust PoV (ion-rs 1.2.0)

Rust port of the resource-exhaustion PoVs for `ion-rs`, ported from the laughter-scanner study
(`rust/harness/drivers/ion-rs`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins ion-rs 1.2.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-list/   list -> stack overflow (StackOverflow analog)
  instances/02-sexp/   sexp -> stack overflow (StackOverflow analog)
  instances/03-struct/   struct -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Ion/rust/ion-rs
cargo run --release --bin pov-01-list
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
