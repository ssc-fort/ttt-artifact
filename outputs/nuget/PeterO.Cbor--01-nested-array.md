# PeterO.Cbor — 01-nested-array

- **pov**: `CBOR/nuget/PeterO.Cbor/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:18:01+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 238417 started
input at level 238418 started
input at level 238419 started
input at level 238420 started
input at level 238421 started
input at level 238422 started
input at level 238423 started
input at level 238424 started
input at level 238425 started
input at level 238426 started
input at level 238427 started
input at level 238428 started
...
timeout reached
reached level 238425
consumer rejected generated inputs; first at level 501: CBORException
--- other exception stacktrace started here --- 
at input level 501 (consumption)
PeterO.Cbor.CBORException: Too deeply nested
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
   at PeterO.Cbor.CBORReader.ReadForFirstByte(Int32 firstbyte)
   at PeterO.Cbor.CBORReader.ReadInternal()
   at PeterO.Cbor.CBORReader.ReadStringArrayMap(Int32 type, Int64 uadditional)
--- other exception stacktrace ends here --- 
note: CBORException first seen at level 501 (consumption); earlier level(s) consumed cleanly
```
