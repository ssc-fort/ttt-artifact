// PoV — Scriban, nested if blocks. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Built from the .NET TTT finding for this loader (results/ttt-analysis.txt): the self-referential
// ScriptIfStatement -> ScriptStatement composite and its triggered parse traversal reachable from
// Template.Parse. A Scriban template with n nested `{{ if a }}` blocks recurses once per level.
// (Nested-conditional templating family, like the mvn/pypi nested-directives instances.)
using System.Text;
using Ttt.PovRunner;
using Scriban;

// `{{ if a }}` repeated n times, then `0`, then `{{ end }}` repeated n times.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var sb = new StringBuilder();
    for (var i = 0; i < n; i++) sb.Append("{{ if a }}");
    sb.Append('0');
    for (var i = 0; i < n; i++) sb.Append("{{ end }}");
    return Encoding.UTF8.GetBytes(sb.ToString());
}

static void Consume(byte[] data)
{
    // Parse builds the statement tree, descending once per nested if.
    Template.Parse(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-if-{0}.scriban");
