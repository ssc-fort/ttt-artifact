'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const { parse } = require('graphql');

const generate = d => { let inner = 'b'; for (let i = 0; i < Math.max(1, d); i++) inner = 'a{' + inner + '}'; return Buffer.from('query{' + inner + '}'); };
function consume(data) { parse(data.toString()); }

run({ generate, consume });
