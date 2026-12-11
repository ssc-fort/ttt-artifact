# experiments/Templating/rust/upon — Rust PoV (upon 0.11.0)

Rust port of the resource-exhaustion PoVs for `upon`, ported from the laughter-scanner study
(`rust/harness/drivers/upon`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins upon 0.11.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-blocks/   blocks -> stack overflow (StackOverflow analog)
  instances/02-filter/   filter -> stack overflow (StackOverflow analog)
  instances/03-parens/   parens -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Templating/rust/upon
cargo run --release --bin pov-01-blocks
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
