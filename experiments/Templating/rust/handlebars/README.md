# experiments/Templating/rust/handlebars — Rust PoV (handlebars 6.4.4)

Rust port of the resource-exhaustion PoVs for `handlebars`, ported from the laughter-scanner study
(`rust/harness/drivers/handlebars`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins handlebars 6.4.4; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-block-render/   block_render -> stack overflow (StackOverflow analog)
  instances/02-subexpr/   subexpr -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Templating/rust/handlebars
cargo run --release --bin pov-01-block-render
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
