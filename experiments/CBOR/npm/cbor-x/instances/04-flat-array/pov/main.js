'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const { decode } = require('cbor-x');

const generate = d => { const n = Math.max(1, d) * 1000; const b = Buffer.alloc(5 + n); b[0] = 0x9a; b.writeUInt32BE(n, 1); return b; };
function consume(data) { decode(data); }

run({ generate, consume });
