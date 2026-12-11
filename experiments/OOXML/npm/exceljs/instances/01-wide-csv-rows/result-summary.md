# 01 — wide-csv-rows  (NPM PoV)

> **kind = ttt** — traceable to the Jelly-backed TTT analysis (`experiments/OOXML/npm/exceljs/results/findings.json`): CSV.read / StringChunk.toBuffer (streaming CSV parse), reachable from read.
> Node PoV on `exceljs` via the shared harness (`ttt/npm/pov-runner.js`): worker-thread watchdog,
> `generate`/`consume` + escalating loop. Run `node pov/main.js` or `./run-all-povs-npm.sh exceljs`.

## 1. What it does
A very wide CSV row is fed to `Workbook.csv.read` -> the CSV.read / StringChunk.toBuffer traversals do work superlinear in the row width.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** exceljs (`consume`).

## 3. Outcome

- **Observed:** `timeout`  (see `outputs/npm/exceljs--01-wide-csv-rows.md`).
- **Note:** introduced with the Jelly call-graph backend; it has no counterpart in the earlier
  js-callgraph-backed npm arm, so there are no committed `input/` samples yet — re-run the PoV to
  produce them.
