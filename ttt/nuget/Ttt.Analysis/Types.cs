namespace Ttt.Analysis;

using Mono.Cecil;

/// <summary>
/// Type-graph helpers: subtype tests and association (component-type) extraction, used by
/// <see cref="CompositeDetector"/>. Encapsulates the <c>Esubtype</c> and <c>Eassoc</c> edges of
/// Definition 1 of the paper. The .NET counterpart of <c>detect/Types.java</c>.
///
/// <para>One simplification over the Java side: .NET generics are reified, so a field's element
/// types are in the field's own <see cref="GenericInstanceType"/> signature. There is no erasure
/// to undo and therefore no <c>SignatureTag</c> string to parse.</para>
/// </summary>
public static class Types
{
    /// Resolve a reference to its definition, tolerating anything the resolver cannot find.
    public static TypeDefinition? Resolve(TypeReference? t)
    {
        if (t == null) return null;
        try { return t.Resolve(); } catch { return null; }
    }

    public static MethodDefinition? Resolve(MethodReference? m)
    {
        if (m == null) return null;
        try { return m.Resolve(); } catch { return null; }
    }

    /// True if <paramref name="sub"/> is a subtype of (assignable to) <paramref name="sup"/>.
    /// Models an <c>Esubtype</c> edge <c>(sub -&gt; sup)</c>: base chain plus interfaces.
    public static bool IsSubtype(TypeDefinition? sub, TypeDefinition? sup)
    {
        if (sub == null || sup == null) return false;
        if (sub.FullName == sup.FullName) return true;

        var seen = new HashSet<string>(StringComparer.Ordinal);
        var work = new Stack<TypeDefinition>();
        work.Push(sub);
        while (work.Count > 0)
        {
            var c = work.Pop();
            if (!seen.Add(c.FullName)) continue;
            if (c.FullName == sup.FullName) return true;
            var b = Resolve(c.BaseType);
            if (b != null) work.Push(b);
            foreach (var i in c.Interfaces)
            {
                var id = Resolve(i.InterfaceType);
                if (id != null) work.Push(id);
            }
        }
        return false;
    }

    /// True if <paramref name="t"/> is a container type: an array, or an IEnumerable that is not a string.
    public static bool IsContainerType(TypeReference? t)
    {
        if (t is ArrayType) return true;
        var d = Resolve(t);
        if (d == null || d.FullName == "System.String") return false;
        return ImplementsByName(d, "System.Collections.IEnumerable");
    }

    private static bool ImplementsByName(TypeDefinition? d, string fullName)
    {
        if (d == null) return false;
        var seen = new HashSet<string>(StringComparer.Ordinal);
        var work = new Stack<TypeDefinition>();
        work.Push(d);
        while (work.Count > 0)
        {
            var c = work.Pop();
            if (!seen.Add(c.FullName)) continue;
            if (c.FullName == fullName) return true;
            var b = Resolve(c.BaseType);
            if (b != null) work.Push(b);
            foreach (var i in c.Interfaces)
            {
                var id = Resolve(i.InterfaceType);
                if (id != null) work.Push(id);
            }
        }
        return false;
    }

    /// <summary>
    /// The component (association-target) types of a field type: for an array the element type;
    /// for a generic collection the type arguments (and the collection type itself); otherwise the
    /// field's own type. <c>System.Object</c>, primitives and strings are excluded to avoid the
    /// trivial "everything is a subtype of Object" match.
    /// </summary>
    public static List<TypeDefinition> ComponentTypes(TypeReference fieldType)
    {
        var acc = new List<TypeDefinition>();
        Collect(fieldType, acc, 0);
        var outp = new List<TypeDefinition>();
        var seen = new HashSet<string>(StringComparer.Ordinal);
        foreach (var c in acc)
        {
            if (Trivial(c)) continue;
            if (seen.Add(c.FullName)) outp.Add(c);
        }
        return outp;
    }

    private static bool Trivial(TypeDefinition c) =>
        c.FullName is "System.Object" or "System.String" or "System.ValueType" or "System.Enum"
        || c.IsPrimitive;

    private static void Collect(TypeReference? t, List<TypeDefinition> acc, int depth)
    {
        if (t == null || depth > 3) return;
        switch (t)
        {
            case ArrayType a:
                Collect(a.ElementType, acc, depth + 1);
                break;
            case GenericInstanceType g:
                foreach (var ga in g.GenericArguments) Collect(ga, acc, depth + 1);
                Add(acc, Resolve(g.ElementType));
                break;
            case ByReferenceType r:
                Collect(r.ElementType, acc, depth + 1);
                break;
            case PointerType:
            case GenericParameter:
                break;
            default:
                Add(acc, Resolve(t));
                break;
        }
    }

    private static void Add(List<TypeDefinition> acc, TypeDefinition? d)
    {
        if (d != null) acc.Add(d);
    }

    /// FIELD / ARRAY / COLLECTION, in the Java analyser's vocabulary so a composite means the same
    /// shape across ecosystems.
    public static string Kind(FieldDefinition f)
    {
        if (f.FieldType is ArrayType) return "ARRAY";
        if (IsContainerType(f.FieldType)) return "COLLECTION";
        return "FIELD";
    }

    /// The source-level name of a field: C# auto-properties compile to a
    /// <c>&lt;Name&gt;k__BackingField</c>, which is noise in a report.
    public static string FieldDisplay(FieldDefinition? f)
    {
        if (f == null) return "(none)";
        var n = f.Name;
        if (n.StartsWith('<'))
        {
            var close = n.IndexOf('>');
            if (close > 1) return n.Substring(1, close - 1);
        }
        return n;
    }

    /// A short, readable method name: <c>Type.Method</c>.
    public static string MethodDisplay(MethodDefinition m) => $"{m.DeclaringType.Name}.{m.Name}";

    /// The full signature, the analogue of Soot's <c>getSignature()</c>, used in findings.json.
    public static string MethodSignature(MethodDefinition m)
    {
        var ps = string.Join(",", m.Parameters.Select(p => p.ParameterType.FullName));
        return $"<{m.DeclaringType.FullName}: {m.ReturnType.FullName} {m.Name}({ps})>";
    }
}
