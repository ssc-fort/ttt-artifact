# experiments/Templating/rust/mustache — Rust PoV (mustache 0.9.0)

Rust port of the resource-exhaustion PoVs for `mustache`, ported from the laughter-scanner study
(`rust/harness/drivers/mustache`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins mustache 0.9.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-compile/   compile -> out-of-memory
  instances/02-render/   render -> out-of-memory
```

## Run one PoV
```
cd experiments/Templating/rust/mustache
cargo run --release --bin pov-01-compile
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
