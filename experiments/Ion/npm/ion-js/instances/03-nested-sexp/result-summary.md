# 03 — nested-sexp  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/Ion/npm/ion-js/results/findings.json`): ParserTextRaw._read_value / _read_sexp_value / _loadValue / _loadStruct / _loadList / _loadSExpression (recursive Ion read), reachable from loadAll.
> Node PoV on `ion-js` via the shared harness (`ttt/npm/pov-runner.js`). Run `node pov/main.js`
> or `./run-all-povs-npm.sh ion-js`.

## 1. What it does
Deeply nested Ion s-expressions `((( ... )))` -> parser recurses -> RangeError.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** ion-js (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (RangeError) / out-of-memory / timeout / other error / other.
Verdict recorded in `outputs/npm/<pkg>--03-nested-sexp.md` after running.
