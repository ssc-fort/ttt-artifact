# experiments/ASN1/rust/simple_asn1 — Rust PoV (simple_asn1 0.6.4)

Rust port of the resource-exhaustion PoVs for `simple_asn1`, ported from the laughter-scanner study
(`rust/harness/drivers/simple_asn1`). Each instance is a self-contained Cargo binary whose
`pov/main.rs` carries `generate(n)` + `consume(data)` and an escalating runner; the target
crate is pinned in `Cargo.toml`. No tests are ported.

```
Cargo.toml         pins simple_asn1 0.6.4; one [[bin]] per instance
results/ttt-analysis.txt   the TTT finding these instances come from
instances/
  instances/01-nest/   nest -> stack overflow (StackOverflow analog)
```

## Run one PoV
```
cd experiments/ASN1/rust/simple_asn1
cargo run --release --bin pov-01-nest
```
The runner escalates the input and ends on an uncaught stack overflow / allocation abort
(the finding) or the 60-second watchdog (`timeout reached`). Per-level output matches the
other ecosystems' PoVs so the same capture/analysis applies.
