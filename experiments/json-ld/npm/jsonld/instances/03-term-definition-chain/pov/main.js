'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const jsonld = require('jsonld');

const generate = d => { const n = Math.max(1, d) * 50; const terms = []; for (let i = 0; i < n; i++) terms.push('"t' + i + '":"http://ex/t' + i + '"'); return Buffer.from('{"@context":{' + terms.join(',') + '},"t0":"x"}'); };
function consume(data) { return jsonld.expand(JSON.parse(data.toString())); }

run({ generate, consume });
