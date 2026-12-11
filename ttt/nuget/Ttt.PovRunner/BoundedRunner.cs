namespace Ttt.PovRunner;

using System.Diagnostics;
using System.Text;

/// <summary>
/// Shared PoV harness for the NuGet ecosystem — the .NET analogue of <c>ttt/npm/pov-runner.js</c>,
/// <c>ttt/go/escalate</c> and the Java <c>harness/BoundedRunner</c>. It emits the same escalating
/// trace the other ecosystems emit, so <c>run-all-povs-nuget.sh</c> and
/// <c>build-analysis-summary.py</c> classify a .NET run with no changes:
/// <code>
///   input at level N started
///   input at level N is B bytes, generated in Xms and consumed in Yms
/// </code>
///
/// <para>A synchronous <c>consume()</c> that recurses or spins cannot be interrupted on the thread
/// it runs on, so — exactly like the Node harness and its worker thread — the escalating loop runs
/// on a dedicated thread with a pinned 1 MB stack and the main thread is the watchdog: after
/// <c>TTT_TIMEOUT</c> seconds it prints <c>timeout reached</c>, re-emits the first exception the
/// loop saw, and exits.</para>
///
/// <para>Failure modes, mirroring the other harnesses:</para>
/// <list type="bullet">
///   <item><c>StackOverflowException</c> — uncatchable in .NET by design: the runtime prints
///   <c>Stack overflow.</c> and aborts the process. That string is what the orchestrator keys on,
///   the counterpart of Node's <c>Maximum call stack size exceeded</c>.</item>
///   <item><c>OutOfMemoryException</c> — catchable, but treated as a crash: reported and the process
///   exits non-zero rather than escalating to the next level.</item>
///   <item>the watchdog deadline — <c>timeout reached</c>.</item>
/// </list>
///
/// <para>The 1 MB stack makes the recursion limit reproducible across machines; the heap is pinned
/// from outside, by <c>DOTNET_GCHeapHardLimit</c>, so an out-of-memory verdict fires at a fixed
/// threshold regardless of physical RAM (see <c>run-all-povs-nuget.sh</c>).</para>
/// </summary>
public static class BoundedRunner
{
    private const int StackBytes = 1 << 20;             // 1 MB, as in the Node worker
    private const int MaxStackFrames = 30;              // bounded stacktraces, as in the Node harness

    private static readonly Stream Out = Console.OpenStandardOutput();

    /// Write one line straight to fd 1 and flush. A buffered writer loses the trace when the
    /// process is aborted by a stack overflow mid-level, which is precisely the interesting case.
    public static void Say(string s)
    {
        var bytes = Encoding.UTF8.GetBytes(s + "\n");
        Out.Write(bytes, 0, bytes.Length);
        Out.Flush();
    }

    private sealed record FirstError(string Name, string Phase, int Level, string Stack);

    /// Shared between the escalating loop and the watchdog thread, so the deadline report can name
    /// the level reached and the first level the consumer rejected.
    private sealed class RunState
    {
        public volatile int Level;
        public volatile bool AnySuccess;
        public FirstError? FirstError;
    }

    /// <summary>
    /// The PoV entry point. With no arguments it escalates g(1), g(2), … until the consumer dies or
    /// the watchdog fires. With <c>--emit &lt;dir&gt; [levels]</c> it just writes the payload family
    /// to disk (the committed <c>input/</c> files), as the Go PoVs' <c>-emit</c> does.
    /// </summary>
    /// <param name="args">the PoV's own <c>Main</c> arguments.</param>
    /// <param name="generate">builds the payload for a level.</param>
    /// <param name="consume">feeds the payload to the library under test.</param>
    /// <param name="inputName">names the emitted files, e.g. <c>nested-array-{0}.toml</c>.</param>
    public static int Run(string[] args, Func<int, byte[]> generate, Action<byte[]> consume,
                          string inputName = "input-{0}.bin")
    {
        for (var i = 0; i < args.Length; i++)
        {
            if (args[i] != "--emit" && args[i] != "-emit") continue;
            var dir = i + 1 < args.Length ? args[i + 1] : "../input";
            var levels = i + 2 < args.Length && int.TryParse(args[i + 2], out var n) ? n : 10;
            Directory.CreateDirectory(dir);
            for (var level = 1; level <= levels; level++)
            {
                var path = Path.Combine(dir, string.Format(inputName, level));
                File.WriteAllBytes(path, generate(level));
                Say($"wrote {path}");
            }
            return 0;
        }

        var timeoutSeconds = int.TryParse(Environment.GetEnvironmentVariable("TTT_TIMEOUT"), out var t) ? t : 60;
        var state = new RunState();
        var done = new ManualResetEventSlim(false);
        var exitCode = 0;

        var worker = new Thread(() =>
        {
            try
            {
                Escalate(generate, consume, state);
            }
            catch (Exception e)
            {
                // OutOfMemoryException and anything else fatal: report and crash, do not escalate.
                Say(BoundedStack(e));
                exitCode = 1;
            }
            finally
            {
                done.Set();
            }
        }, StackBytes)
        {
            IsBackground = true,
            Name = "ttt-pov",
        };
        worker.Start();

        if (done.Wait(TimeSpan.FromSeconds(timeoutSeconds)))
        {
            return exitCode;
        }

        // Watchdog deadline. Re-emit the first exception here, where it always survives the
        // orchestrator's tail cap — the same end-state protocol as the other ecosystems'.
        Say("timeout reached");
        Say($"reached level {state.Level}");
        var err = state.FirstError;
        var anySuccess = state.AnySuccess;
        if (err != null)
        {
            // The line build-analysis-summary.py keys on (the Go harness emits the same): a parser
            // hardened with a depth/size guard rejects every level past the guard, so the PoV never
            // blows up — it just spins until the watchdog, and the timeout must not be read as a
            // stalled or completed run.
            Say($"consumer rejected generated inputs; first at level {err.Level}: {err.Name}");
            Say("--- other exception stacktrace started here --- ");
            Say($"at input level {err.Level} ({err.Phase})");
            Say(err.Stack);
            Say("--- other exception stacktrace ends here --- ");
            if (!anySuccess)
                Say($"other error: {err.Name} (first seen at level {err.Level}, {err.Phase})");
            else
                Say($"note: {err.Name} first seen at level {err.Level} ({err.Phase}); " +
                    "earlier level(s) consumed cleanly");
        }
        // Hard, unconditional exit: a thread stuck in a hot loop cannot be aborted on .NET Core, so
        // termination never depends on the worker noticing anything.
        Out.Flush();
        Environment.Exit(3);
        return 3;
    }

    private static void Escalate(Func<int, byte[]> generate, Action<byte[]> consume, RunState state)
    {
        var reported = new HashSet<string>(StringComparer.Ordinal);
        for (var depth = 1; ; depth++)
        {
            state.Level = depth;
            // Invariant A: log the level BEFORE consuming, so the first output always survives even
            // when this level crashes or hangs with no further output.
            Say($"input at level {depth} started");
            var phase = "generation";
            try
            {
                var t0 = Stopwatch.GetTimestamp();
                var data = generate(depth);
                var t1 = Stopwatch.GetTimestamp();
                phase = "consumption";
                consume(data);
                var t2 = Stopwatch.GetTimestamp();
                state.AnySuccess = true;
                Say($"input at level {depth} is {data.Length} bytes, " +
                    $"generated in {Ms(t0, t1)}ms and consumed in {Ms(t1, t2)}ms");
            }
            catch (OutOfMemoryException)
            {
                throw;      // crash analog -> not caught here
            }
            catch (Exception e)
            {
                // Invariant B: a benign per-level exception in generation OR consumption -> keep
                // escalating, but capture the first one (re-emitted by the watchdog) and print a
                // bounded stacktrace once per distinct type instead of swallowing it.
                var name = e.GetType().Name;
                var stack = BoundedStack(e);
                state.FirstError ??= new FirstError(name, phase, depth, stack);
                if (reported.Add(name))
                {
                    Say("--- other exception stacktrace started here --- ");
                    Say($"at input level {depth} ({phase})");
                    Say(stack);
                    Say("--- other exception stacktrace ends here --- ");
                }
            }
        }
    }

    private static long Ms(long from, long to) => (to - from) * 1000 / Stopwatch.Frequency;

    private static string BoundedStack(Exception e)
    {
        var text = $"{e.GetType().FullName}: {e.Message}\n{e.StackTrace}";
        var lines = text.Split('\n');
        return string.Join("\n", lines.Take(MaxStackFrames));
    }
}
