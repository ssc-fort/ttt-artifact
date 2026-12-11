# experiments/XSLT-XPath/rust/sxd-xpath — Rust PoV (sxd-xpath 0.4.2)

Rust port of the resource-exhaustion PoVs for `sxd-xpath`, ported from the laughter-scanner study
(`rust/harness/drivers/sxd-xpath`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins sxd-xpath 0.4.2; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-addchain/   addchain -> stack overflow (StackOverflow analog)
  instances/02-parens/   parens -> stack overflow (StackOverflow analog)
  instances/03-predicate/   predicate -> stack overflow (StackOverflow analog)
  instances/04-unary/   unary -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/XSLT-XPath/rust/sxd-xpath
cargo run --release --bin pov-01-addchain
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
