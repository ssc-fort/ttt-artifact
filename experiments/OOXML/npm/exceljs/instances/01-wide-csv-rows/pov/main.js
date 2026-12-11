'use strict';
// Jelly-TTT-informed PoV — OOXML/npm/exceljs / 01-wide-csv-rows (hand-crafted).
// Jelly flagged CSV.read / StringChunk.toBuffer as traversals reachable from the CSV read entry.
// exceljs has no sibling npm PoV instance to port, so a very large CSV is fed to Workbook.csv.read to
// drive the streaming CSV parser. Uses the shared npm harness (ttt/npm/pov-runner.js), located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const ExcelJS = require('exceljs');
const { Readable } = require('stream');

const generate = d => { const n = Math.max(1, d) * 1000; return Buffer.from(Array.from({ length: n }, (_, i) => `${i},a,b,c,d,e`).join('\n')); };
function consume(data) { const wb = new ExcelJS.Workbook(); return wb.csv.read(Readable.from(data)); }

run({ generate, consume });
