// PoV — DynamicExpresso.Core, flat arithmetic. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner).
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// A flat left-associative arithmetic expression `1+1+1+...+1` (n ones). Even with no parentheses the
// recursive-descent parser builds a deep left-leaning AST / recurses once per operand. Ported from the
// mvn commons-jexl3 04-flat-arithmetic instance; DynamicExpresso's grammar recursion is not a type
// composite, so this is a hand-designed amplifier for the expression format.
using System.Text;
using Ttt.PovRunner;
using DynamicExpresso;

static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var sb = new StringBuilder("1");
    for (var i = 1; i < n; i++) sb.Append("+1");
    return Encoding.UTF8.GetBytes(sb.ToString());
}

static void Consume(byte[] data) => new Interpreter().Parse(Encoding.UTF8.GetString(data));

return BoundedRunner.Run(args, Generate, Consume, "flat-arithmetic-{0}.txt");
