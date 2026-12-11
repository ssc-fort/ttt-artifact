namespace Ttt.Analysis;

using System.Text;
using System.Text.Json;
using System.Text.Json.Nodes;
using Mono.Cecil;

/// <summary>
/// The result of a TTT analysis run, rendered in the shape of Table 3 of the paper, and as the
/// shared <c>findings.json</c> every ecosystem's consumers read. The .NET counterpart of
/// <c>model/Report.java</c>.
///
/// <para>The shared keys carry the same names and meanings as the Java, PyCG, Jelly and Go
/// analysers: <c>target</c>, <c>analysisMillis</c>, <c>composites</c>, <c>traversals</c>,
/// <c>triggeredTraversals</c>. Everything .NET-specific is additive, in keys the other consumers
/// ignore: <c>assemblies</c>, <c>callGraph</c> and <c>compositeParamMethods</c>.</para>
/// </summary>
public sealed class Report
{
    public string Target { get; }
    public List<Composite> Composites { get; } = new();
    public List<string> CompositeParamMethods { get; } = new();
    public List<Traversal> Traversals { get; } = new();
    public List<Trigger> Triggered { get; } = new();
    public List<string> Assemblies { get; } = new();
    public long AnalysisMillis { get; set; }
    public int CallGraphMethods { get; set; }
    public int CallGraphEdges { get; set; }

    public Report(string target) => Target = target;

    /// A one-line summary in the shape of a Table 3 row.
    public string SummaryRow() =>
        $"{Target,-24} time={AnalysisMillis / 1000.0,5:F1}s  topology={Composites.Count,-4}  " +
        $"methods(composite)={CompositeParamMethods.Count,-4}  traversals={Traversals.Count,-3}  " +
        $"triggered={Triggered.Count,-3}";

    public string Render()
    {
        var sb = new StringBuilder();
        sb.AppendLine("==================================================================");
        sb.AppendLine($"TTT analysis report (Cecil/IL backend): {Target}");
        sb.AppendLine($"assemblies: {string.Join(", ", Assemblies)}");
        sb.AppendLine($"call graph: {CallGraphMethods} methods, {CallGraphEdges} edges (CHA)");
        sb.AppendLine($"time: {AnalysisMillis / 1000.0:F1} s");
        sb.AppendLine("==================================================================");
        sb.AppendLine();

        sb.AppendLine($"TOPOLOGY  — composites (self-referential many-to-many types)  [{Composites.Count}]");
        foreach (var c in Composites) sb.AppendLine($"  {c}");

        sb.AppendLine();
        sb.AppendLine($"METHODS with a composite-typed parameter  [{CompositeParamMethods.Count}]");
        for (var i = 0; i < Math.Min(CompositeParamMethods.Count, 50); i++)
            sb.AppendLine($"  {CompositeParamMethods[i]}");
        if (CompositeParamMethods.Count > 50)
            sb.AppendLine($"  ... ({CompositeParamMethods.Count - 50} more)");

        sb.AppendLine();
        sb.AppendLine($"TRAVERSAL — recursive methods over a composite (flow-confirmed)  [{Traversals.Count}]");
        foreach (var t in Traversals) sb.AppendLine($"  {t}");

        sb.AppendLine();
        sb.AppendLine($"TRIGGER   — traversals reachable from the entry point  [{Triggered.Count}]");
        foreach (var g in Triggered)
        {
            sb.AppendLine($"  {g}");
            if (g.CallPath.Count > 0)
                sb.AppendLine("      path: " + string.Join(" -> ", g.CallPath.Select(Types.MethodDisplay)));
        }
        sb.AppendLine();
        return sb.ToString();
    }

    public string ToJson()
    {
        var composites = new JsonArray();
        foreach (var c in Composites)
        {
            composites.Add(new JsonObject
            {
                ["container"] = c.Container.FullName,
                ["component"] = c.Component.FullName,
                ["intermediate"] = c.Intermediate?.FullName,
                ["field"] = c.Field == null ? null : Types.FieldDisplay(c.Field),
                ["kind"] = c.Kind,
            });
        }

        var traversals = new JsonArray();
        foreach (var t in Traversals)
        {
            traversals.Add(new JsonObject
            {
                ["method"] = Types.MethodSignature(t.Method),
                ["componentType"] = t.ComponentType.FullName,
                ["flowConfirmed"] = t.FlowConfirmed,
            });
        }

        var triggered = new JsonArray();
        foreach (var g in Triggered)
        {
            triggered.Add(new JsonObject
            {
                ["method"] = Types.MethodSignature(g.Traversal.Method),
                ["entryPoint"] = Types.MethodSignature(g.EntryPoint),
                ["callPathLength"] = g.CallPath.Count,
            });
        }

        var assemblies = new JsonArray();
        foreach (var a in Assemblies) assemblies.Add(a);

        var root = new JsonObject
        {
            ["target"] = Target,
            ["backend"] = "cecil",
            ["analysisMillis"] = AnalysisMillis,
            ["assemblies"] = assemblies,
            ["callGraph"] = new JsonObject
            {
                ["methods"] = CallGraphMethods,
                ["edges"] = CallGraphEdges,
            },
            ["composites"] = composites,
            ["compositeParamMethods"] = CompositeParamMethods.Count,
            ["traversals"] = traversals,
            ["triggeredTraversals"] = triggered,
        };
        return root.ToJsonString(new JsonSerializerOptions { WriteIndented = true }) + "\n";
    }
}
