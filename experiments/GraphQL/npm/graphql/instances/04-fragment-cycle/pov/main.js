'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const { parse } = require('graphql');

const generate = d => { const n = Math.max(1, d); let s = 'query{...F1}'; for (let k = 1; k <= n; k++) { const nxt = k < n ? k + 1 : 1; s += ' fragment F' + k + ' on Query{b ...F' + nxt + '}'; } return Buffer.from(s); };
function consume(data) { parse(data.toString()); }

run({ generate, consume });
