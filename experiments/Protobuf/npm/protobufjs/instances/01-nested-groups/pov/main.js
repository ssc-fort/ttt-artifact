'use strict';
const path = require('path'), fs = require('fs');
function findRunner(d){ while(d!==path.dirname(d)){ const p=path.join(d, 'ttt', 'npm', 'pov-runner.js'); if(fs.existsSync(p)) return p; d=path.dirname(d);} throw new Error('pov-runner not found'); }
const { run } = require(findRunner(__dirname));
const protobuf = require('protobufjs');

const generate = d=>{ const n=Math.max(1,d)*100; return Buffer.concat([Buffer.alloc(n,0x0b), Buffer.alloc(n,0x0c)]); };
function consume(data) { const r = protobuf.Reader.create(data); while (r.pos < r.len) { r.skipType(r.uint32() & 7); } }

run({ generate, consume });
