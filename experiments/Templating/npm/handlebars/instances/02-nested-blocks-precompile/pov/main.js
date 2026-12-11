'use strict';
// Jelly-TTT-informed PoV — Templating/npm/handlebars / 02-nested-blocks-precompile.
// Jelly flagged `main` (recursive code generation) as a traversal reachable from
// Handlebars.precompile; deeply nested block helpers drive the recursive codegen over the AST.
// Uses the shared npm harness (ttt/npm/pov-runner.js), located by walking up.
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'ttt', 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('ttt/npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const Handlebars = require('handlebars');

const generate = d => { const n = Math.max(1, d); return Buffer.from('{{#if x}}'.repeat(n) + 'y' + '{{/if}}'.repeat(n)); };
function consume(data) { return Handlebars.precompile(data.toString()); }

run({ generate, consume });
