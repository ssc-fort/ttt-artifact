# 01 — nested-groups-compile  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `com.google.re2j.Compiler.compile(Regexp) / Simplify.simplify(Regexp) / Regexp.maxCap() (recursive over the nested Regexp AST)`.
> Java PoV on `re2j` (com.google.re2j:re2j:1.8). Build+run with `./run-all-povs-mvn.sh re2j` (needs Maven Central).

## 1. What it does
Deeply nested regex groups `(((...)))` build a deeply nested `Regexp` AST; RE2/J's compiler (`Compiler.compile` / `Simplify.simplify` / `Regexp.maxCap`) recurses over it. RE2/J's linear-time guarantee covers *matching*, not *compilation depth*.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** com.google.re2j.Pattern.compile (`consume`).

## 3. Outcome
Escalates depth by 1 (no multiplier) so the compile-time curve is observable. Three possible verdicts, all informative: **stackoverflow** (compiler recursion hits the JVM limit), **time blowout** (RE2/J's AST compile is super-linear in nesting — a real caveat on the "linear-time" claim, which covers *matching* only), or **other error** (a program-size / group-count guard fires first). The 60s watchdog bounds the run; use `TTT_TIMEOUT=20` for a faster check. Verdict in `outputs/mvn/re2j--01-nested-groups-compile.md`.
