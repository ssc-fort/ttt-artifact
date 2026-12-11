'use strict';
const path = require('path'), fs = require('fs');
function findRunner(d){ while(d!==path.dirname(d)){ const p=path.join(d, 'ttt', 'npm', 'pov-runner.js'); if(fs.existsSync(p)) return p; d=path.dirname(d);} throw new Error('pov-runner not found'); }
const { run } = require(findRunner(__dirname));
const protobuf = require('protobufjs');

const generate = d=>{ const n=Math.max(1,d)*200; const b=Buffer.alloc(2*n); for(let i=0;i<n;i++){ b[2*i]=0x08; b[2*i+1]=0x00; } return b; };
function consume(data) { const r = protobuf.Reader.create(data); while (r.pos < r.len) { r.skipType(r.uint32() & 7); } }

run({ generate, consume });
