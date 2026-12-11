package io.github.ssc_fort.experiments.jsonld;

import io.github.ssc_fort.ttt.harness.BoundedRunner;
import io.github.ssc_fort.ttt.harness.GrowthClassifier;
import io.github.ssc_fort.ttt.harness.MetamorphicOracle;
import io.github.ssc_fort.ttt.harness.Trial;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The titanium-json-ld experiment: for every {@link Workload} it generates {@code g(n)} for
 * n = 1..MAX, expands/frames each with titanium under the bounded runner, and classifies cost
 * growth with the metamorphic oracle. Artifacts are written per instance under
 * {@code experiments/json-ld/mvn/titanium-json-ld/instances/<id>/{analysis,input}}.
 *
 * <p>Run: {@code mvn -q compile exec:java -Dexec.args="20 8000 3 experiments/json-ld/mvn/titanium-json-ld"}
 */
public final class Bench {

    public static void main(String[] args) throws Exception {
        int maxDepth = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        long capMillis = args.length > 1 ? Long.parseLong(args[1]) : 8_000;
        int repeats = args.length > 2 ? Integer.parseInt(args[2]) : 3;
        Path base = Paths.get(args.length > 3 ? args[3] : "experiments/json-ld/mvn/titanium-json-ld");

        System.out.printf("JSON-LD experiment: depths 1..%d, cap %d ms, %d repeats (min)%n",
                maxDepth, capMillis, repeats);
        System.out.println("titanium-json-ld: " + titaniumVersion());

        Map<String, String> verdicts = new LinkedHashMap<>();
        for (Workload w : JsonLdWorkloads.all()) {
            try {
                verdicts.put(w.name(), runWorkload(w, maxDepth, capMillis, repeats, base));
            } catch (Throwable t) {
                verdicts.put(w.name(), "SKIPPED (" + t.getClass().getSimpleName()
                        + (t.getMessage() != null ? ": " + firstLine(t.getMessage()) : "") + ")");
            }
        }

        System.out.println("\n================= SUMMARY (one row per candidate) =================");
        for (Map.Entry<String, String> e : verdicts.entrySet())
            System.out.printf("  %-16s %s%n", e.getKey(), e.getValue());
        System.out.println("\n(see results/JSONLD-CANDIDATES.md and each instances/<id>/result-summary.md)");
    }

    private static String runWorkload(Workload w, int maxDepth, long capMillis, int repeats, Path base)
            throws Exception {
        for (int i = 0; i < 3; i++) w.trigger(w.generate(Math.min(3, maxDepth)));   // JIT warm-up

        List<Trial> trials = new ArrayList<>();
        for (int n = 1; n <= maxDepth; n++) {
            byte[] input = w.generate(n);
            Trial best = null;
            for (int r = 0; r < repeats; r++) {
                Trial t = BoundedRunner.trial(n, input.length, capMillis, () -> triggerQuietly(w, input));
                if (best == null || (!t.censored && t.cost < best.cost) || (best.censored && !t.censored)) best = t;
                if (t.censored) { best = t; break; }
            }
            trials.add(best);
        }

        GrowthClassifier.Classification c = GrowthClassifier.classify(trials);
        boolean sup = c.isSuperLinear(MetamorphicOracle.DEFAULT_MIN_DEGREE);
        String verdict = c + "  -> " + (sup ? "SUPER-LINEAR (DoS candidate — confirm & disclose)"
                                            : "not super-linear");
        System.out.println("\n=== " + w.name() + "  [" + w.targets() + "] ===");
        System.out.print(MetamorphicOracle.report(trials));

        Path analysisDir = base.resolve("instances").resolve(w.instanceDir()).resolve("analysis");
        Files.createDirectories(analysisDir);
        StringBuilder csv = new StringBuilder("n,bytes,cost,censored,ms\n");
        for (Trial t : trials)
            csv.append(t.n).append(',').append(t.size).append(',').append(t.cost)
               .append(',').append(t.censored).append(',').append(t.elapsedMillis).append('\n');
        Files.write(analysisDir.resolve("harness.csv"), csv.toString().getBytes(StandardCharsets.UTF_8));
        Files.write(analysisDir.resolve("verdict.txt"),
                ("workload: " + w.name() + "\ntargets: " + w.targets()
                 + "\ntitanium: " + titaniumVersion() + "\nwhen: " + LocalDateTime.now()
                 + "\nstatus: " + (sup ? "SUPER-LINEAR" : "not super-linear")
                 + "\ndetail: " + verdict + "\n").getBytes(StandardCharsets.UTF_8));
        int sample = Math.min(8, maxDepth);
        Files.write(analysisDir.resolve("sample-" + w.name() + "-" + sample + "." + w.inputExtension()),
                w.generate(sample));
        return verdict;
    }

    private static void triggerQuietly(Workload w, byte[] input) {
        try { w.trigger(input); }
        catch (StackOverflowError | OutOfMemoryError e) { throw e; }
        catch (Throwable t) { /* controlled parse/eval error is not a blow-up */ }
    }

    private static String firstLine(String s) { int i = s.indexOf('\n'); return i < 0 ? s : s.substring(0, i); }

    private static String titaniumVersion() {
        try {
            String v = Class.forName("com.apicatalog.jsonld.JsonLd").getPackage().getImplementationVersion();
            return v != null ? v : "(see pom: 1.7.0)";
        } catch (Throwable t) { return "(see pom: 1.7.0)"; }
    }
}
