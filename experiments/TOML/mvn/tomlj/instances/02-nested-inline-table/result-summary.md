# 02 — nested-inline-table  (mvn PoV)

> **kind = ttt** — TTT-informed, targets `org.antlr.v4.runtime.atn.PredictionContext.merge / RuleContext.accept (ANTLR parse recursion)` (see `results/ttt-analysis.txt`).
> Java PoV on `tomlj` (org.tomlj:tomlj:1.1.1). Build+run with `./run-all-povs-mvn.sh tomlj` (needs Maven Central).

## 1. What it does
Deeply nested TOML inline tables `a = {b = {b = ...}}` -> ANTLR parser recurses -> StackOverflowError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** tomlj (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/tomlj--02-nested-inline-table.md` after running.
