'use strict';
// PoV — one wide block mapping of n unique keys. The payload shape is the one in
// disclosures/yaml/03-duplicate-key-scan/poc/poc.js: `k${i}: ${i}` per line.
//
// Width rather than depth, and a mapping rather than a sequence. That combination is
// what no other instance in this library generates: 02-nested-flow-mapping is a
// mapping but holds one key per map, and 04-flat-sequence is wide but a sequence, so
// the duplicate-key membership test never runs against a non-empty array.
// Uses the shared NPM harness (ttt/npm/pov-runner.js) located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const YAML = require('yaml');

const generate = d => { const n = Math.max(1, d); return Buffer.from(Array.from({ length: n }, (_, i) => `k${i}: ${i}`).join('\n') + '\n'); };
function consume(data) { YAML.parse(data.toString()); }

run({ generate, consume });
