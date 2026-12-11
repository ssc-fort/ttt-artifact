'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const AjvMod = require('ajv'); const Ajv = AjvMod.default || AjvMod;

const generate = d => { void d; return Buffer.from('{"$id":"https://e/r","$defs":{"n":{"type":"object","properties":{"self":{"$ref":"#/$defs/n"}}}},"$ref":"#/$defs/n"}'); };
function consume(data) { const a = new Ajv({ strict: false }); a.compile(JSON.parse(data.toString())); }

run({ generate, consume });
