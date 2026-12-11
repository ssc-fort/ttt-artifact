# experiments/HOCON/rust/hocon — Rust PoV (hocon 0.9.0)

Rust port of the resource-exhaustion PoVs for `hocon`, ported from the laughter-scanner study
(`rust/harness/drivers/hocon`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins hocon 0.9.0; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-arr/   arr -> stack overflow (StackOverflow analog)
  instances/02-obj/   obj -> stack overflow (StackOverflow analog)
  instances/03-subst/   subst -> out-of-memory
```

## Run one PoV
```
cd experiments/HOCON/rust/hocon
cargo run --release --bin pov-01-arr
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
