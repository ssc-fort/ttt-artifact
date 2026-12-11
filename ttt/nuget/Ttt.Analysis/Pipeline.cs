namespace Ttt.Analysis;

using System.Diagnostics;
using System.Runtime.InteropServices;
using Mono.Cecil;

/// <summary>
/// The analysis pipeline: load the assemblies restored from NuGet with Mono.Cecil, build a CHA call
/// graph over IL, run the three detectors (Topology, Traversal, Trigger) and return the report.
/// Separated from <see cref="Program"/> so <c>calibrate.sh</c> and any future test project can run
/// it on the known-answer fixtures. The .NET counterpart of <c>TTTAnalysis.analyze()</c>.
/// </summary>
public sealed class Pipeline
{
    public string Package { get; init; } = "";
    public string? Target { get; init; }
    public List<string> Assemblies { get; init; } = new();
    public List<string> EntryFuncs { get; init; } = new();
    public bool AllClasses { get; init; }
    public bool OnlyConfirmed { get; init; }

    /// Runs the full pipeline. Returns null when there is nothing analysable in <see cref="Package"/>.
    public Report? Analyze()
    {
        var sw = Stopwatch.StartNew();

        var resolver = new DefaultAssemblyResolver();
        resolver.AddSearchDirectory(Package);
        // The analyser runs on the same runtime it reads, so the shared framework is where System.*
        // references resolve from. Resolution failures are tolerated everywhere (the Soot
        // `allow_phantom_refs` equivalent); this only makes them rarer.
        resolver.AddSearchDirectory(RuntimeEnvironment.GetRuntimeDirectory());
        var readerParams = new ReaderParameters { AssemblyResolver = resolver, ReadSymbols = false };

        var appAssemblies = new List<AssemblyDefinition>();
        foreach (var dll in Directory.GetFiles(Package, "*.dll").OrderBy(p => p, StringComparer.Ordinal))
        {
            var name = Path.GetFileNameWithoutExtension(dll);
            if (Assemblies.Count > 0)
            {
                if (!Assemblies.Contains(name, StringComparer.OrdinalIgnoreCase)) continue;
            }
            else if (Ns.FrameworkAssembly(name)) continue;

            try { appAssemblies.Add(AssemblyDefinition.ReadAssembly(dll, readerParams)); }
            catch (Exception e) { Console.Error.WriteLine($"note: skipping {name}: {e.GetType().Name}"); }
        }
        if (appAssemblies.Count == 0) return null;

        var appTypes = new List<TypeDefinition>();
        foreach (var asm in appAssemblies)
        {
            foreach (var mod in asm.Modules) CollectTypes(mod.Types, appTypes);
        }

        var target = Target ?? string.Join(",", appAssemblies.Select(a => a.Name.Name));
        var report = new Report(target);
        report.Assemblies.AddRange(appAssemblies.Select(a => $"{a.Name.Name} {a.Name.Version}"));

        // --- Topology ---
        var composites = new CompositeDetector(AllClasses ? WithDependencies(appTypes) : appTypes).Detect();
        report.Composites.AddRange(composites);

        // Methods worth analysing for recursion: every application method, plus the methods of the
        // composite types themselves (which may live in a dependency).
        var relevant = new HashSet<MethodDefinition>();
        foreach (var t in appTypes)
        {
            foreach (var m in t.Methods) relevant.Add(m);
        }
        foreach (var c in composites)
        {
            foreach (var t in new[] { c.Container, c.Component, c.Intermediate })
            {
                if (t == null) continue;
                foreach (var m in t.Methods) relevant.Add(m);
            }
        }

        var cg = new CallGraphModel(relevant);
        report.CallGraphMethods = cg.Methods.Count;
        report.CallGraphEdges = cg.EdgeCount;

        // --- Traversal ---
        var td = new TraversalDetector(cg, composites);
        foreach (var m in relevant.Where(td.HasCompositeParam))
            report.CompositeParamMethods.Add(Types.MethodSignature(m));
        report.CompositeParamMethods.Sort(StringComparer.Ordinal);

        var traversals = td.Detect(relevant);
        if (OnlyConfirmed) traversals.RemoveAll(t => !t.FlowConfirmed);
        report.Traversals.AddRange(traversals);

        // --- Trigger ---
        var entryPoints = EntryPoints(appTypes, EntryFuncs);
        report.Triggered.AddRange(new TriggerDetector(cg, entryPoints).Detect(traversals));

        report.AnalysisMillis = sw.ElapsedMilliseconds;
        return report;
    }

    private static void CollectTypes(IEnumerable<TypeDefinition> types, List<TypeDefinition> acc)
    {
        foreach (var t in types)
        {
            acc.Add(t);
            if (t.HasNestedTypes) CollectTypes(t.NestedTypes, acc);
        }
    }

    /// With <c>--all-classes</c>, widen the composite search to the types of the assemblies the
    /// application assemblies reference (the <c>--all-classes</c> flag of the Java driver).
    private static List<TypeDefinition> WithDependencies(List<TypeDefinition> appTypes)
    {
        var outp = new List<TypeDefinition>(appTypes);
        var seen = new HashSet<string>(appTypes.Select(t => t.Module.Assembly.Name.Name), StringComparer.Ordinal);
        foreach (var t in appTypes.ToList())
        {
            foreach (var r in t.Module.AssemblyReferences)
            {
                if (!seen.Add(r.Name)) continue;
                AssemblyDefinition? dep = null;
                try { dep = t.Module.AssemblyResolver.Resolve(r); } catch { /* phantom */ }
                if (dep == null) continue;
                foreach (var mod in dep.Modules) CollectTypes(mod.Types, outp);
            }
        }
        return outp;
    }

    /// Entry points: the public methods named by <c>--entry-func</c>; with none given, every public
    /// method of the application types (the Java driver's fallback).
    private static List<MethodDefinition> EntryPoints(List<TypeDefinition> appTypes, List<string> names)
    {
        var eps = new List<MethodDefinition>();
        foreach (var t in appTypes)
        {
            if (!t.IsPublic && !t.IsNestedPublic) continue;
            foreach (var m in t.Methods)
            {
                if (!m.IsPublic || !m.HasBody) continue;
                if (names.Count > 0 && !names.Contains(m.Name, StringComparer.Ordinal)) continue;
                eps.Add(m);
            }
        }
        return eps;
    }
}
