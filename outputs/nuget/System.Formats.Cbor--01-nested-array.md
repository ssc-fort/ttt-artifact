# System.Formats.Cbor — 01-nested-array

- **pov**: `CBOR/nuget/System.Formats.Cbor/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:19:02+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 611802 started
input at level 611803 started
input at level 611804 started
input at level 611805 started
input at level 611806 started
input at level 611807 started
input at level 611808 started
input at level 611809 started
input at level 611810 started
input at level 611811 started
input at level 611812 started
input at level 611813 started
...
timeout reached
reached level 611809
consumer rejected generated inputs; first at level 65: CborContentException
--- other exception stacktrace started here --- 
at input level 65 (consumption)
System.Formats.Cbor.CborContentException: The depth of the CBOR data exceeded the maximum allowed depth of 64.
   at System.Formats.Cbor.CborReader.EnsureMaxDepthNotExceeded()
   at System.Formats.Cbor.CborReader.ReadStartArray()
   at System.Formats.Cbor.CborReader.TrySkipNextNode(Int32& depth)
   at System.Formats.Cbor.CborReader.TrySkipToAncestor(Int32 depth, Boolean disableConformanceModeChecks)
   at System.Formats.Cbor.CborReader.SkipValue(Boolean disableConformanceModeChecks)
   at Program.<<Main>$>g__Consume|0_1(Byte[] data) in /Users/jens/Development/TTT2.0/experiments/CBOR/nuget/System.Formats.Cbor/instances/01-nested-array/pov/Program.cs:line 27
   at Ttt.PovRunner.BoundedRunner.Escalate(Func`2 generate, Action`1 consume, RunState state) in /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/BoundedRunner.cs:line 169
--- other exception stacktrace ends here --- 
note: CborContentException first seen at level 65 (consumption); earlier level(s) consumed cleanly
```
