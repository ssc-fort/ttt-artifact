'use strict';
// PoV — TOML/npm/smol-toml / 03-wide-table  (manual). Uses the shared harness (ttt/npm/pov-runner.js).
//
// A flat TOML table of n unique keys. Width rather than depth, and no nesting at all — the two
// sibling instances are both depth shapes (nested arrays, nested inline tables) and neither
// exercises the per-key path more than a handful of times.
//
// parseKey locates the dot separator with `ctx.s.indexOf('.', ctx.p)` (src/struct.ts:97), which is
// not bounded by endPtr even though the slice on the next line is. A bare key such as `k0` contains
// no dot, so the search runs to the end of the document and every key rescans the whole remainder.
// Cost is therefore quadratic in the number of keys.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const toml = require('smol-toml');

const generate = d => { const n = Math.max(1, d); return Buffer.from(Array.from({ length: n }, (_, i) => `k${i} = ${i}`).join('\n') + '\n'); };
function consume(data) { toml.parse(data.toString()); }

run({ generate, consume });
