'use strict';
// PoV — ported from the js-yaml instance of the same name onto eemeli/yaml (npm `yaml`).
// Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const YAML = require('yaml');

// NB: the js-yaml original had `L.join('\\n')` in a non-template string, emitting a literal
// backslash-n and producing a one-line document that never parsed. Fixed here.
const generate = d => { const n = Math.max(2, d); const L = ['a0: &a0 [x]']; for (let i = 1; i < n; i++) L.push('a' + i + ': &a' + i + ' [*a' + (i - 1) + ',*a' + (i - 1) + ']'); L.push('root: *a' + (n - 1)); return Buffer.from(L.join('\n') + '\n'); };
function consume(data) { YAML.parse(data.toString()); }

run({ generate, consume });
