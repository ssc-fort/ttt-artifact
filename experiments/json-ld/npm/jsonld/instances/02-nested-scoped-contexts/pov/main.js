'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const jsonld = require('jsonld');

const generate = d => { const n = Math.max(1, d) * 10; let o = '{"@id":"http://ex/i"}'; for (let i = 0; i < n; i++) o = '{"p":' + o + '}'; return Buffer.from('{"@context":{"p":"http://ex/p"},"p":' + o + '}'); };
function consume(data) { return jsonld.expand(JSON.parse(data.toString())); }

run({ generate, consume });
