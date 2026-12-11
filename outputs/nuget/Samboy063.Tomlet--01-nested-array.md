# Samboy063.Tomlet — 01-nested-array

- **pov**: `TOML/nuget/Samboy063.Tomlet/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:44:45+1300
- **result**: stackoverflow (rc=134)
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
exit 134; most frequent managed frames:
2998    at Tomlet.TomlParser.ReadValue(Tomlet.TomletStringReader)
2997    at Tomlet.TomlParser.ReadArray(Tomlet.TomletStringReader)
   1    at Ttt.PovRunner.BoundedRunner+<>c__DisplayClass6_0.<Run>b__0()
   1    at Ttt.PovRunner.BoundedRunner.Escalate(System.Func`2<Int32,Byte[]>, System.Action`1<Byte[]>, RunState)
```
