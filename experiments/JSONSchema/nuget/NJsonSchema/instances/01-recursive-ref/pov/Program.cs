// PoV — NJsonSchema, recursive $ref. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Built from the .NET TTT finding for this loader (results/ttt-analysis.txt): the triggered
// JsonSchemaValidator.Validate traversal over the self-referential schema node, reachable from
// JsonSchema.FromJsonAsync + Validate. A schema whose node $ref's itself, validated against an
// instance nested n deep, makes the validator recurse once per level. (Same recursive-$ref payload
// family as the mvn erosb/networknt / pypi jsonschema instances of this name.)
using System.Text;
using Ttt.PovRunner;
using NJsonSchema;
using Newtonsoft.Json;
using Newtonsoft.Json.Linq;

// A schema that refers to itself: the "next" property is the whole schema again.
const string SchemaText =
    "{\"type\":\"object\",\"properties\":{\"next\":{\"$ref\":\"#\"}}}";

// Load the recursive schema once (FromJsonAsync is the entry point named by run-ttt.sh).
var schema = JsonSchema.FromJsonAsync(SchemaText).GetAwaiter().GetResult();

// An instance object nested n deep under the "next" property.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var sb = new StringBuilder();
    for (var i = 0; i < n; i++) sb.Append("{\"next\":");
    sb.Append("{}");
    for (var i = 0; i < n; i++) sb.Append('}');
    return Encoding.UTF8.GetBytes(sb.ToString());
}

void Consume(byte[] data)
{
    // Parse with Newtonsoft's depth cap lifted (default 64) so the payload reaches the validator;
    // otherwise we would only measure the JSON reader's depth guard, not the recursive-$ref
    // validation this instance targets.
    using var reader = new JsonTextReader(new StringReader(Encoding.UTF8.GetString(data))) { MaxDepth = null };
    var token = JToken.ReadFrom(reader);
    // Validate walks the instance against the recursive schema node, descending once per level.
    schema.Validate(token);
}

return BoundedRunner.Run(args, Generate, Consume, "recursive-ref-{0}.json");
