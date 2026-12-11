'use strict';
// PoV — generated. Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const yaml = require('js-yaml');

// NB: this previously had `L.join('\\n')` in a non-template string, emitting a literal backslash-n
// and producing a one-line document that never parsed — every level threw
// `bad indentation of a mapping entry (1:12)` at level 1. Fixed 2026-10-06; the `yaml` port of this
// instance had already been corrected.
const generate = d => { const n = Math.max(2, d); const L = ['a0: &a0 [x]']; for (let i = 1; i < n; i++) L.push('a' + i + ': &a' + i + ' [*a' + (i - 1) + ',*a' + (i - 1) + ']'); L.push('root: *a' + (n - 1)); return Buffer.from(L.join('\n') + '\n'); };
function consume(data) { yaml.load(data.toString()); }

run({ generate, consume });
