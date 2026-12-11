'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const JSON5 = require('json5');

const generate = d => Buffer.from('['.repeat(Math.max(1, d)) + ']'.repeat(Math.max(1, d)));
function consume(data) { JSON5.parse(data.toString()); }

run({ generate, consume });
