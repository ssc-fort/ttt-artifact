package io.github.ssc_fort.experiments.poi;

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
 * The POI experiment, generalised and organised per TTT instance. For <b>every</b>
 * {@link Workload} it generates {@code g(n)} for n = 1..MAX, parses/evaluates each with POI under
 * the bounded runner, and classifies cost growth with the metamorphic oracle. Each workload's
 * artifacts are written into its own instance folder:
 *
 * <pre>
 *   experiments/poi/mvn/poi-ooxml/instances/&lt;id&gt;/analysis/harness.csv     the cost curve
 *   experiments/poi/mvn/poi-ooxml/instances/&lt;id&gt;/analysis/verdict.txt     classification + super-linear?
 *   experiments/poi/mvn/poi-ooxml/instances/&lt;id&gt;/input/&lt;name&gt;-&lt;k&gt;.&lt;ext&gt;   a sample generated input
 * </pre>
 *
 * A workload whose format/schema is unavailable is skipped (not fatal). Finally it reports which
 * catalogued composites still lack a generator (need crafted binary inputs).
 *
 * <p>Run: {@code mvn -q compile exec:java -Dexec.args="20 8000 3 experiments/poi/mvn/poi-ooxml"}
 */
public final class Bench {

    /** Catalogued composites (results/TTT-POI-CANDIDATES.md) with no automatic generator yet.
     *  All six instances now have a generator, so this is empty. */
    private static final String[][] NO_GENERATOR = {};

    public static void main(String[] args) throws Exception {
        int maxDepth = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        long capMillis = args.length > 1 ? Long.parseLong(args[1]) : 8_000;
        int repeats = args.length > 2 ? Integer.parseInt(args[2]) : 3;
        Path base = Paths.get(args.length > 3 ? args[3] : "experiments/poi/mvn/poi-ooxml");

        System.out.printf("POI experiment: depths 1..%d, cap %d ms, %d repeats (min)%n",
                maxDepth, capMillis, repeats);
        String poi = poiVersion();
        System.out.println("POI version: " + poi);

        Map<String, String> verdicts = new LinkedHashMap<>();
        for (Workload w : PoiWorkloads.all()) {
            try {
                verdicts.put(w.name(), runWorkload(w, maxDepth, capMillis, repeats, base, poi));
            } catch (Throwable t) {
                String msg = "SKIPPED (" + t.getClass().getSimpleName()
                        + (t.getMessage() != null ? ": " + firstLine(t.getMessage()) : "") + ")";
                verdicts.put(w.name(), msg);
                writeVerdict(base, w, "SKIPPED", msg, poi);
            }
        }

        System.out.println("\n================= SUMMARY (one row per TTT instance) =================");
        for (Map.Entry<String, String> e : verdicts.entrySet())
            System.out.printf("  %-16s %s%n", e.getKey(), e.getValue());

        if (NO_GENERATOR.length == 0) {
            System.out.println("\nAll catalogued composites have a generator (instances 01-06 covered).");
        } else {
            System.out.println("\nCatalogued composites still needing a crafted input (no generator yet):");
            for (String[] s : NO_GENERATOR) System.out.println("  - " + s[0] + " : " + s[1]);
        }
        System.out.println("\n(see results/TTT-POI-CANDIDATES.md and each instances/<id>/result-summary.md)");
    }

    private static String runWorkload(Workload w, int maxDepth, long capMillis, int repeats,
                                      Path base, String poi) throws Exception {
        // JIT warm-up so small-n trials aren't dominated by class loading / compilation
        for (int i = 0; i < 3; i++) w.trigger(w.generate(Math.min(3, maxDepth)));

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
        String verdictLine = c + "  -> " + (sup ? "SUPER-LINEAR (DoS candidate — confirm & disclose)"
                                                : "not super-linear");
        System.out.println("\n=== " + w.name() + "  [" + w.targets() + "] ===");
        System.out.print(MetamorphicOracle.report(trials));

        // per-instance run artifacts live in analysis/ (git-ignored); the committed input corpus
        // in input/ is left untouched.
        Path analysisDir = instanceDir(base, w).resolve("analysis");
        Files.createDirectories(analysisDir);

        StringBuilder csv = new StringBuilder("n,bytes,cost,censored,ms\n");
        for (Trial t : trials)
            csv.append(t.n).append(',').append(t.size).append(',').append(t.cost)
               .append(',').append(t.censored).append(',').append(t.elapsedMillis).append('\n');
        Files.write(analysisDir.resolve("harness.csv"), csv.toString().getBytes(StandardCharsets.UTF_8));

        // a sample generated input for inspection (into analysis/, not the committed input/)
        int sample = Math.min(8, maxDepth);
        Files.write(analysisDir.resolve("sample-" + w.name() + "-" + sample + "." + w.inputExtension()),
                w.generate(sample));

        writeVerdict(base, w, sup ? "SUPER-LINEAR" : "not super-linear", verdictLine, poi);
        return verdictLine;
    }

    private static Path instanceDir(Path base, Workload w) {
        return base.resolve("instances").resolve(w.instanceDir());
    }

    private static void writeVerdict(Path base, Workload w, String status, String detail, String poi) {
        try {
            Path dir = instanceDir(base, w).resolve("analysis");
            Files.createDirectories(dir);
            String body = "workload: " + w.name() + "\n"
                    + "targets: " + w.targets() + "\n"
                    + "poi: " + poi + "\n"
                    + "when: " + LocalDateTime.now() + "\n"
                    + "status: " + status + "\n"
                    + "detail: " + detail + "\n";
            Files.write(dir.resolve("verdict.txt"), body.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { }
    }

    /** Trigger, letting only blow-up errors (SOF/OOM) escape; other parse errors are swallowed. */
    private static void triggerQuietly(Workload w, byte[] input) {
        try {
            w.trigger(input);
        } catch (StackOverflowError | OutOfMemoryError e) {
            throw e;                                  // genuine blow-up witnesses
        } catch (Throwable t) {
            // a controlled parse/eval exception is not a blow-up — ignore
        }
    }

    private static String firstLine(String s) {
        int i = s.indexOf('\n');
        return i < 0 ? s : s.substring(0, i);
    }

    private static String poiVersion() {
        try {
            String v = Class.forName("org.apache.poi.Version").getPackage().getImplementationVersion();
            return v != null ? v : "(see pom: 5.5.1)";
        } catch (Throwable t) { return "(see pom: 5.5.1)"; }
    }
}
