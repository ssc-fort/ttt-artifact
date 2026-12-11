# experiments/Templating/rust/minijinja — Rust PoV (minijinja 3.1.0)

Rust port of the resource-exhaustion PoVs for `minijinja`, ported from the laughter-scanner study
(`rust/harness/drivers/minijinja`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins minijinja 3.1.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-add/   add -> stack overflow (StackOverflow analog)
  instances/02-minus/   minus -> stack overflow (StackOverflow analog)
  instances/03-not/   not -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Templating/rust/minijinja
cargo run --release --bin pov-01-add
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
