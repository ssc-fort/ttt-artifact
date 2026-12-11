'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const { decode } = require('cbor-x');

const generate = d => { const n = Math.max(1, d); const b = Buffer.alloc(2 * n + 1); for (let i = 0; i < n; i++) { b[2 * i] = 0xa1; b[2 * i + 1] = 0x00; } b[2 * n] = 0x00; return b; };
function consume(data) { decode(data); }

run({ generate, consume });
