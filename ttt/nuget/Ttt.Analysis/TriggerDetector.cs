namespace Ttt.Analysis;

using Mono.Cecil;

/// <summary>
/// Detects Triggers (Definition 6): traversal methods reachable from a program entry point via the
/// call graph. A reachable traversal is a <em>triggered traversal</em>, the final and most
/// actionable output of the analysis (Table 3, last column). The .NET counterpart of
/// <c>detect/TriggerDetector.java</c>.
/// </summary>
public sealed class TriggerDetector
{
    private readonly CallGraphModel _cg;
    private readonly IReadOnlyList<MethodDefinition> _entryPoints;

    public TriggerDetector(CallGraphModel cg, IReadOnlyList<MethodDefinition> entryPoints)
    {
        _cg = cg;
        _entryPoints = entryPoints;
    }

    public List<Trigger> Detect(IEnumerable<Traversal> traversals)
    {
        var outp = new List<Trigger>();
        foreach (var t in traversals)
        {
            foreach (var ep in _entryPoints)
            {
                var path = _cg.PathFrom(ep, t.Method);
                if (path == null) continue;
                outp.Add(new Trigger(ep, t, path));
                break;      // one witnessing entry point is enough
            }
        }
        return outp;
    }
}
