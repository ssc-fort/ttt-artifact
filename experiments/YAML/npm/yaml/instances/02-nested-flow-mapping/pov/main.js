'use strict';
// PoV — ported from the js-yaml instance of the same name onto eemeli/yaml (npm `yaml`).
// Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const YAML = require('yaml');

const generate = d => { const n = Math.max(1, d); return Buffer.from('{a: '.repeat(n) + '1' + '}'.repeat(n)); };
function consume(data) { YAML.parse(data.toString()); }

run({ generate, consume });
