# experiments/Markdown/rust/markdown-it — Rust PoV (markdown-it 0.6.1)

Rust port of the resource-exhaustion PoVs for `markdown-it`, ported from the laughter-scanner study
(`rust/harness/drivers/markdown-it`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins markdown-it 0.6.1; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-blockquote/   blockquote -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/Markdown/rust/markdown-it
cargo run --release --bin pov-01-blockquote
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
