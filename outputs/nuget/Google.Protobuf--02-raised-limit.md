# Google.Protobuf — 02-raised-limit

- **pov**: `Protobuf/nuget/Google.Protobuf/instances/02-raised-limit/pov`
- **timestamp**: 2026-12-08T13:38:38+1300
- **result**: stackoverflow (rc=134)
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
exit 134; most frequent managed frames:
1997    at Google.Protobuf.UnknownFieldSet.MergeFieldFrom(Google.Protobuf.ParseContext ByRef)
1996    at Google.Protobuf.UnknownFieldSet.MergeGroupFrom(Google.Protobuf.ParseContext ByRef)
1996    at Google.Protobuf.ParsingPrimitivesMessages.ReadGroup(Google.Protobuf.ParseContext ByRef, Int32, Google.Protobuf.UnknownFieldSet)
   1    at Ttt.PovRunner.BoundedRunner+<>c__DisplayClass6_0.<Run>b__0()
```
