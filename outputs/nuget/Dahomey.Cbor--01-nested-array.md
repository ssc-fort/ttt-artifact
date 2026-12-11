# Dahomey.Cbor — 01-nested-array

- **pov**: `CBOR/nuget/Dahomey.Cbor/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:17:00+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 290456 started
input at level 290457 started
input at level 290458 started
input at level 290459 started
input at level 290460 started
input at level 290461 started
input at level 290462 started
input at level 290463 started
input at level 290464 started
input at level 290465 started
input at level 290466 started
input at level 290467 started
...
timeout reached
reached level 290464
consumer rejected generated inputs; first at level 65: CborException
--- other exception stacktrace started here --- 
at input level 65 (consumption)
Dahomey.Cbor.CborException: [65] CBOR nesting depth exceeded the configured maximum of 64. Raise CborOptions.MaxDepth if the data is genuinely this deeply nested. Failed to deserialize from "$".
   at Dahomey.Cbor.Serialization.CborReader.ThrowCbor(String message)
   at Dahomey.Cbor.Serialization.CborReader.EnterNestedItem()
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.ICborArrayReader<Dahomey.Cbor.Serialization.Converters.CborValueConverter.ArrayReaderContext>.ReadArrayItem(CborReader& reader, ArrayReaderContext& context)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Dahomey.Cbor.Serialization.Converters.ICborConverter<Dahomey.Cbor.ObjectModel.CborArray>.Read(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.ReadCborValue(CborReader& reader)
   at Dahomey.Cbor.Serialization.Converters.CborValueConverter.Read(CborReader& reader)
--- other exception stacktrace ends here --- 
note: CborException first seen at level 65 (consumption); earlier level(s) consumed cleanly
```
