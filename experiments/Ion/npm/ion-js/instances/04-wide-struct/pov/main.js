'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const ion = require('ion-js');

const generate = d => { const n = Math.max(1, d) * 100; let f = []; for (let i = 0; i < n; i++) f.push('f' + i + ':1'); return Buffer.from('{' + f.join(',') + '}'); };
function consume(data) { return ion.load(data.toString()); }

run({ generate, consume });
