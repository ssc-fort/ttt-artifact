# experiments/TOML/rust/taplo — Rust PoV (taplo 0.14.0)

Rust port of the resource-exhaustion PoVs for `taplo`, ported from the laughter-scanner study
(`rust/harness/drivers/taplo`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins taplo 0.14.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-arr/   arr -> stack overflow (StackOverflow analog)
  instances/02-format/   format -> time blowout (super-linear)
  instances/03-tbl/   tbl -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/TOML/rust/taplo
cargo run --release --bin pov-01-arr
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
