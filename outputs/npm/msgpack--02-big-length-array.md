# msgpack — 02-big-length-array

- **pov**: `MessagePack/npm/msgpack/instances/02-big-length-array/pov`
- **timestamp**: 2026-08-17T10:25:43+1200
- **result**: other (rc=1)
- **runner**: node

## trace

```
input at level 1 started
...
input at level 1 started
RangeError: Offset is outside the bounds of the DataView
    at DataView.prototype.getUint8 (<anonymous>)
    at Decoder.readU8 (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/node_modules/@msgpack/msgpack/dist.cjs/Decoder.cjs:677:33)
    at Decoder.readHeadByte (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/node_modules/@msgpack/msgpack/dist.cjs/Decoder.cjs:573:34)
    at Decoder.doDecodeSync (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/node_modules/@msgpack/msgpack/dist.cjs/Decoder.cjs:310:35)
    at Decoder.decode (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/node_modules/@msgpack/msgpack/dist.cjs/Decoder.cjs:193:33)
    at decode (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/node_modules/@msgpack/msgpack/dist.cjs/decode.cjs:17:20)
    at consume (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/instances/02-big-length-array/pov/main.js:9:26)
    at /Users/jens/Development/TTT2.0/npm/pov-runner.js:92:23
    at run (/Users/jens/Development/TTT2.0/npm/pov-runner.js:121:7)
    at Object.<anonymous> (/Users/jens/Development/TTT2.0/experiments/MessagePack/npm/msgpack/instances/02-big-length-array/pov/main.js:11:1)
```
