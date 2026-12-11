# 03 — alias-bomb

> **Status: input GENERATED (see input/); run is a TIMEOUT — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No.** YamlDotNet shares anchored nodes by reference rather than expanding each alias, so the classic
"billion laughs" amplification does not occur: input size and per-level consume cost grow only
linearly. The escalating run reached depth ~4335 (~125 KB, ~10ms per level) and ended in the watchdog
timeout — no `StackOverflowException`, no `OutOfMemoryException`, no hang disproportionate to input.

## 2. The TTT instance
- **Payload family:** the YAML alias bomb — `aN: &aN [*a{N-1}, *a{N-1}]` chained, so a naive expander
  would materialise 2^N nodes.
- **Provenance:** `ported` from `experiments/YAML/npm/js-yaml/instances/03-alias-bomb`. Built from YAML
  format knowledge (anchors/aliases), not from a finding of this analysis.
- **Outcome:** timeout (no amplification; reference sharing defuses the bomb).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.yaml`): `a0: &a0 [x]` then `ai: &ai [*a{i-1},*a{i-1}]` for
`i = 1..n-1`, ending `root: *a{n-1}`.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Every level consumes in ~10ms; the run ends in the watchdog timeout.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins YamlDotNet 18.1.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) alias bomb; consume via Deserialize<object>
input/
  alias-bomb-{1..10}.yaml
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
