// PoV — Tomlyn, nested array. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner): generate g(n),
// consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
using System.Text;
using Ttt.PovRunner;
using Tomlyn;
using Tomlyn.Model;

// A TOML array nested n deep — `a = [[[[…1…]]]]` — so parsing and model-building recurse once per
// level while the document grows by two bytes. Same payload family as the smol-toml / tomlj /
// tomlkit / BurntSushi-toml instances of this name.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    return Encoding.UTF8.GetBytes("a = " + new string('[', n) + "1" + new string(']', n));
}

static void Consume(byte[] data)
{
    // Deserializing to TomlTable parses and then walks the parse events to build the runtime
    // model, so it exercises both the parser's descent and the model builder's. (Tomlyn 2.x
    // replaced the 1.x `Toml.ToModel` facade with `TomlSerializer`.)
    TomlSerializer.Deserialize<TomlTable>(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-array-{0}.toml");
