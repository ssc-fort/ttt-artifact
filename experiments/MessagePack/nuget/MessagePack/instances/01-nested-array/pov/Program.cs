// PoV — MessagePack (MessagePack-CSharp), nested MessagePack array. Uses the shared NuGet harness
// (ttt/nuget/Ttt.PovRunner): generate g(n), consume, one line per level until the consumer dies or the
// watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Built from the .NET TTT finding for this loader (results/ttt-analysis.txt): the recursive array
// deserialization reachable from MessagePackSerializer.Deserialize. A fixarray-of-one header (0x91)
// nested n deep around an empty fixarray (0x90); deserializing into object walks the item tree with
// the standard resolver, descending once per nested array. (Same nested-array payload family as the
// mvn/pypi/npm MessagePack instances.)
using Ttt.PovRunner;
using MessagePack;

// n nested single-element arrays (fixarray count 1 => 0x91) around an empty fixarray (0x90).
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var b = new byte[n + 1];
    for (var i = 0; i < n; i++) b[i] = 0x91;
    b[n] = 0x90;
    return b;
}

static void Consume(byte[] data)
{
    // Deserialize into object with the standard resolver: nested arrays decode into object[]
    // recursively, descending once per level.
    MessagePackSerializer.Deserialize<object>(data, MessagePackSerializerOptions.Standard);
}

return BoundedRunner.Run(args, Generate, Consume, "nested-array-{0}.msgpack");
