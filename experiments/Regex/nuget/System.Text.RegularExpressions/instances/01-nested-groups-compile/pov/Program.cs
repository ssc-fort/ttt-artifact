// PoV — System.Text.RegularExpressions (runtime regex), nested-group compile. Uses the shared NuGet
// harness (ttt/nuget/Ttt.PovRunner): generate g(n), consume, one line per level until the consumer dies
// or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Hand-crafted amplifier (manual) for the regex format: a pattern of n nested groups `(((a)))`,
// compiled by `new Regex(pattern)`. The pattern compiler (RegexParser) turns the pattern into a node
// tree; nested groups drive its group-parsing recursion. Same payload family as the pypi re /
// mvn re2j / go regexp nested-groups-compile instances.
using System.Text;
using System.Text.RegularExpressions;
using Ttt.PovRunner;

// `(` repeated n times, then `a`, then `)` repeated n times.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var sb = new StringBuilder();
    sb.Append('(', n);
    sb.Append('a');
    sb.Append(')', n);
    return Encoding.UTF8.GetBytes(sb.ToString());
}

static void Consume(byte[] data)
{
    // Compiling the pattern parses the nested groups into the regex node tree.
    _ = new Regex(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-groups-compile-{0}.re");
