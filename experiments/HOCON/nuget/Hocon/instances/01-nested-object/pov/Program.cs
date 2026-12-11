// PoV — Hocon (akkadotnet/HOCON), nested object. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Built from the .NET TTT finding for this loader (results/ttt-analysis.txt): the self-referential
// HOCON object/value composite and its triggered parse traversal reachable from HoconParser.Parse.
// A HOCON object `{a:{a:{a:...0...}}}` nested n deep, parsed by HoconParser.ParseString, recurses once
// per level. (Same nested-object payload family as the mvn typesafe-config / pypi pyhocon instances.)
using System.Text;
using Ttt.PovRunner;
using Hocon;

// `{a:` repeated n times, then `0`, then `}` repeated n times — an object nested n deep.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var sb = new StringBuilder();
    for (var i = 0; i < n; i++) sb.Append("{a:");
    sb.Append('0');
    for (var i = 0; i < n; i++) sb.Append('}');
    return Encoding.UTF8.GetBytes(sb.ToString());
}

static void Consume(byte[] data)
{
    // Parses the HOCON document into the config tree, descending once per nested object.
    HoconParser.Parse(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-object-{0}.conf");
