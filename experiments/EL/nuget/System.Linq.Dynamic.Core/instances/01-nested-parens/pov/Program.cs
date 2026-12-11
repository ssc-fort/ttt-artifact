// PoV — System.Linq.Dynamic.Core, nested parentheses. Uses the shared NuGet harness
// (ttt/nuget/Ttt.PovRunner): generate g(n), consume, one line per level until the consumer dies or the
// watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Ported from experiments/EL/mvn/commons-jexl3/instances/01-nested-parens (expression-grammar
// nested-parentheses family). The .NET analysis found 0 composites / 0 triggered traversals here,
// because the recursion lives in the recursive-descent expression grammar rather than over a
// composite data structure the TTT topology model captures. The PoV parses `((((1))))` via
// DynamicExpressionParser.ParseLambda.
using System.Linq.Expressions;
using System.Text;
using Ttt.PovRunner;
using System.Linq.Dynamic.Core;

// `n` nested parentheses around 1.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    return Encoding.UTF8.GetBytes(new string('(', n) + "1" + new string(')', n));
}

static void Consume(byte[] data)
{
    // Parse the expression with no parameters; the recursive-descent parser descends once per paren.
    DynamicExpressionParser.ParseLambda(Array.Empty<ParameterExpression>(), null, Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-parens-{0}.txt");
