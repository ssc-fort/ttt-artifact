namespace Ttt.Analysis;

/// <summary>
/// Command-line driver of the .NET TTT analysis. Takes the shared CLI every ecosystem's
/// <c>run-ttt.sh</c> uses:
/// <code>
///   ttt-dotnet --package &lt;dir&gt; [--assembly Name ...] [--entry-func Parse ...]
///              [--emit-json results/findings.json] [--all-classes] [--only-confirmed]
/// </code>
///
/// <para><c>--package &lt;dir&gt;</c> is a directory of assemblies — in practice the publish output
/// of a one-line project that has a <c>PackageReference</c> on the pinned version of the library
/// under analysis, so the analyser never takes a dependency on its targets. <c>--assembly</c> names
/// which of them is the library (default: every non-framework assembly in the directory).</para>
///
/// <para>Exit code 1 means "triggered traversals found" — a RESULT, not a failure — matching the
/// Java, PyCG, Jelly and Go analysers.</para>
///
/// Reference: Rasheed, Dietrich, Tahir. "Caught in the Web: DoS Vulnerabilities in Parsers for
/// Structured Data." ESORICS 2021, LNCS 12972, pp. 67-85.
/// </summary>
public static class Program
{
    public static int Main(string[] argv)
    {
        var args = Args.Parse(argv);
        if (args == null) return 2;

        var report = new Pipeline
        {
            Package = args.Package,
            Target = args.Target,
            Assemblies = args.Assemblies,
            EntryFuncs = args.EntryFuncs,
            AllClasses = args.AllClasses,
            OnlyConfirmed = args.OnlyConfirmed,
        }.Analyze();

        if (report == null)
        {
            Console.Error.WriteLine($"error: no analysable assembly in {args.Package}" +
                (args.Assemblies.Count > 0 ? $" matching {string.Join(",", args.Assemblies)}" : ""));
            return 3;
        }

        Console.Write(report.Render());
        Console.WriteLine(report.SummaryRow());

        if (args.EmitJson != null)
        {
            try
            {
                File.WriteAllText(args.EmitJson, report.ToJson());
                Console.WriteLine($"wrote findings JSON to {args.EmitJson}");
            }
            catch (IOException e)
            {
                Console.Error.WriteLine($"could not write JSON: {e.Message}");
            }
        }
        return report.Triggered.Count > 0 ? 1 : 0;
    }

    /// <summary>The shared CLI, parsed by hand so the tool needs no dependency but Cecil.</summary>
    private sealed class Args
    {
        public string Package = "";
        public string? Target;
        public string? EmitJson;
        public List<string> Assemblies = new();
        public List<string> EntryFuncs = new();
        public bool AllClasses;
        public bool OnlyConfirmed;

        public static Args? Parse(string[] argv)
        {
            var a = new Args();
            for (var i = 0; i < argv.Length; i++)
            {
                switch (argv[i])
                {
                    case "--package": a.Package = Next(argv, ref i); break;
                    case "--assembly": a.Assemblies.Add(Next(argv, ref i)); break;
                    case "--entry-func": a.EntryFuncs.Add(Next(argv, ref i)); break;
                    case "--emit-json": a.EmitJson = Next(argv, ref i); break;
                    case "--target": a.Target = Next(argv, ref i); break;
                    case "--all-classes": a.AllClasses = true; break;
                    case "--only-confirmed": a.OnlyConfirmed = true; break;
                    case "--max-files":
                        Next(argv, ref i);
                        Console.Error.WriteLine("note: --max-files is accepted and ignored — this " +
                                                "analysis works on whole assemblies, so there is no " +
                                                "per-file budget to cap.");
                        break;
                    case "-h":
                    case "--help":
                        Console.Error.WriteLine(
                            "usage: ttt-dotnet --package <dir> [--assembly Name ...] [--entry-func Name ...]\n" +
                            "                  [--emit-json <out>] [--target <label>] [--all-classes] [--only-confirmed]");
                        return null;
                    default:
                        Console.Error.WriteLine($"error: unknown option {argv[i]}");
                        return null;
                }
            }
            if (string.IsNullOrEmpty(a.Package) || !Directory.Exists(a.Package))
            {
                Console.Error.WriteLine("error: --package <dir> is required and must exist");
                return null;
            }
            return a;
        }

        private static string Next(string[] argv, ref int i) => ++i < argv.Length ? argv[i] : "";
    }
}
