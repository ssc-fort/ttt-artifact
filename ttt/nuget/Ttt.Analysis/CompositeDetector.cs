namespace Ttt.Analysis;

using Mono.Cecil;

/// <summary>
/// Detects Composite topologies (Definition 4). A composite is a container type <c>cont</c> that
/// has an association (a field, an array element, or a generic collection element) to a component
/// type <c>comp</c>, such that <c>cont</c> is a subtype of <c>comp</c>. That self-referential shape
/// is what makes a many-to-many object graph — and therefore a SerialDoS-style payload — possible.
///
/// <para>Both a direct association and a one-hop indirect association (through an intermediate
/// holder type such as SnakeYAML's <c>NodeTuple</c>, or YamlDotNet's <c>YamlMappingNode</c>
/// key/value pairs) are recognised. The .NET counterpart of <c>detect/CompositeDetector.java</c>.</para>
/// </summary>
public sealed class CompositeDetector
{
    private readonly IReadOnlyList<TypeDefinition> _scope;

    /// <param name="scope">Types to consider as containers: the application assemblies' types when
    /// <c>--all-classes</c> is off, every loaded type when it is on.</param>
    public CompositeDetector(IReadOnlyList<TypeDefinition> scope) => _scope = scope;

    public List<Composite> Detect()
    {
        var result = new List<Composite>();
        var seen = new HashSet<string>(StringComparer.Ordinal);

        foreach (var cont in _scope)
        {
            if (cont.IsInterface) continue;
            if (Ns.Denied(cont)) continue;          // skip BCL plumbing (keeps System.Collections)

            foreach (var f in cont.Fields)
            {
                if (f.IsStatic) continue;
                foreach (var comp in Types.ComponentTypes(f.FieldType))
                {
                    if (Ns.Denied(comp)) continue;
                    Composite? c;
                    if (Types.IsSubtype(cont, comp))
                    {
                        // Direct composite: cont has a field of (a collection of) comp, and cont <: comp.
                        c = new Composite(cont, comp, f, null, Types.Kind(f));
                    }
                    else
                    {
                        // One-hop indirect: the field holds a holder type whose own fields reach a
                        // comp2 with cont <: comp2 (the NodeTuple shape).
                        c = Indirect(cont, comp, f);
                    }
                    if (c != null && seen.Add(Key(c))) result.Add(c);
                }
            }
        }
        return result;
    }

    private static Composite? Indirect(TypeDefinition cont, TypeDefinition mid, FieldDefinition viaField)
    {
        if (Ns.Denied(mid)) return null;
        foreach (var mf in mid.Fields)
        {
            if (mf.IsStatic) continue;
            foreach (var comp2 in Types.ComponentTypes(mf.FieldType))
            {
                if (Ns.Denied(comp2)) continue;
                if (Types.IsSubtype(cont, comp2))
                    return new Composite(cont, comp2, viaField, mid, "INDIRECT");
            }
        }
        return null;
    }

    private static string Key(Composite c) =>
        $"{c.Container.FullName}|{c.Component.FullName}|{c.Field?.Name}|{c.Intermediate?.FullName}|{c.Kind}";
}
