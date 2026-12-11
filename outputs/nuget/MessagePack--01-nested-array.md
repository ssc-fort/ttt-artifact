# MessagePack — 01-nested-array

- **pov**: `MessagePack/nuget/MessagePack/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:34:24+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 352943 started
input at level 352944 started
input at level 352945 started
input at level 352946 started
input at level 352947 started
input at level 352948 started
input at level 352949 started
input at level 352950 started
input at level 352951 started
input at level 352952 started
input at level 352953 started
input at level 352954 started
...
timeout reached
reached level 352951
consumer rejected generated inputs; first at level 501: MessagePackSerializationException
--- other exception stacktrace started here --- 
at input level 501 (consumption)
MessagePack.MessagePackSerializationException: Failed to deserialize System.Object value.
   at MessagePack.MessagePackSerializer.Deserialize[T](MessagePackReader& reader, MessagePackSerializerOptions options)
   at MessagePack.MessagePackSerializer.Deserialize[T](ReadOnlyMemory`1 buffer, MessagePackSerializerOptions options, CancellationToken cancellationToken)
   at Program.<<Main>$>g__Consume|0_1(Byte[] data) in /Users/jens/Development/TTT2.0/experiments/MessagePack/nuget/MessagePack/instances/01-nested-array/pov/Program.cs:line 30
   at Ttt.PovRunner.BoundedRunner.Escalate(Func`2 generate, Action`1 consume, RunState state) in /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/BoundedRunner.cs:line 169
--- other exception stacktrace ends here --- 
note: MessagePackSerializationException first seen at level 501 (consumption); earlier level(s) consumed cleanly
```
