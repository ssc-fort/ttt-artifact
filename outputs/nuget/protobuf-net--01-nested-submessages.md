# protobuf-net — 01-nested-submessages

- **pov**: `Protobuf/nuget/protobuf-net/instances/01-nested-submessages/pov`
- **timestamp**: 2026-12-08T13:38:39+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 14139 started
input at level 14140 started
input at level 14141 started
input at level 14142 started
input at level 14143 started
input at level 14144 started
input at level 14145 started
input at level 14146 started
input at level 14147 started
input at level 14148 started
input at level 14149 started
input at level 14150 started
...
timeout reached
reached level 14150
consumer rejected generated inputs; first at level 512: InvalidOperationException
--- other exception stacktrace started here --- 
at input level 512 (consumption)
System.InvalidOperationException: Maximum model depth exceeded (see TypeModel.MaxDepth): 512
   at ProtoBuf.ProtoReader.State.ThrowInvalidOperationException(String message) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1022
   at ProtoBuf.ProtoReader.State.ThrowTooDeep() in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1016
   at ProtoBuf.ProtoReader.State.StartSubItem() in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 722
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1227
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
   at ProtoBuf.Internal.Serializers.SimpleCompiledSerializer`1.ProtoBuf.Serializers.ISerializer<T>.Read(State& state, T value) in /_1/protobuf-net/Internal/Serializers/CompiledSerializer.cs:line 107
   at ProtoBuf.ProtoReader.State.ReadMessage[TSerializer,T](SerializerFeatures features, T value, TSerializer& serializer) in /_1/protobuf-net.Core/ProtoReader.State.ReadMethods.cs:line 1228
   at proto_2(State&, Node)
--- other exception stacktrace ends here --- 
note: InvalidOperationException first seen at level 512 (consumption); earlier level(s) consumed cleanly
```
