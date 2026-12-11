'use strict';
// PoV — ported from the js-yaml instance of the same name onto eemeli/yaml (npm `yaml`).
// Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const YAML = require('yaml');

// New shape, specific to this library: merge keys (<<) resolve their source via Alias.resolve()
// rather than Alias.toJS(), skipping both the maxAliasCount counter and the ctx.anchors result
// memo. Nesting that doubles per level therefore costs 2^n. The `%YAML 1.1` directive is what
// activates the merge tag, so no caller opt-in is needed.
const generate = d => { const n = Math.max(2, d); const L = ['%YAML 1.1', '---', 'a0: &a0 {k0: v, k1: v, k2: v, k3: v}']; for (let i = 1; i < n; i++) L.push('a' + i + ': &a' + i + ' {<<: [*a' + (i - 1) + ', *a' + (i - 1) + ']}'); return Buffer.from(L.join('\n') + '\n'); };
function consume(data) { YAML.parse(data.toString()); }

run({ generate, consume });
