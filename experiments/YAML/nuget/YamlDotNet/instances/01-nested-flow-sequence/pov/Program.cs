// PoV — YamlDotNet, nested flow sequence. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
using System.Text;
using Ttt.PovRunner;
using YamlDotNet.Serialization;

// A YAML flow sequence nested n deep — `[[[[…]]]]` — so composing and deserialising recurse once
// per level while the document grows by two bytes. The same payload family as the js-yaml,
// snakeyaml, PyYAML and go-yaml instances of this name.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    return Encoding.UTF8.GetBytes(new string('[', n) + new string(']', n));
}

static void Consume(byte[] data)
{
    var deserializer = new DeserializerBuilder().Build();
    deserializer.Deserialize<object>(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-flow-sequence-{0}.yaml");
