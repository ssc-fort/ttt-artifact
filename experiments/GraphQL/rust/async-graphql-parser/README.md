# experiments/GraphQL/rust/async-graphql-parser — Rust PoV (async-graphql-parser 7.2.1)

Rust port of the resource-exhaustion PoVs for `async-graphql-parser`, ported from the laughter-scanner study
(`rust/harness/drivers/async-graphql-parser`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins async-graphql-parser 7.2.1; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-value/   value -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/GraphQL/rust/async-graphql-parser
cargo run --release --bin pov-01-value
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
