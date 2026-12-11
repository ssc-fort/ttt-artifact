package io.github.ssc_fort.ttt.harness;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The self-validating oracle used by PoV tests: sweep a depth-parameterised generator, run each
 * input under a runtime cap, and decide whether cost grows super-linearly in input size.
 *
 * <p>Typical use in a PoV JUnit test:
 * <pre>{@code
 *   boolean vulnerable = MetamorphicOracle.sweep(
 *       2, 12, 2000,                              // n = 2..12, 2s cap per trial
 *       n -> Generators.snakeYamlMergeBomb(n),    // g(n) -> bytes
 *       bytes -> new Yaml().load(new String(bytes)));  // trigger (drives CostProbe via agent)
 *   assertTrue(vulnerable);
 * }</pre>
 */
public final class MetamorphicOracle {

    public static final double DEFAULT_MIN_DEGREE = 1.5;

    private MetamorphicOracle() {}

    /** Run the full sweep and return the trials (for reporting). */
    public static List<Trial> runSweep(int lo, int hi, long capMillis,
                                       IntFunction<byte[]> generator,
                                       java.util.function.Consumer<byte[]> trigger) {
        List<Trial> trials = new ArrayList<>();
        for (int n = lo; n <= hi; n++) {
            byte[] input = generator.apply(n);
            Trial t = BoundedRunner.trial(n, input.length, capMillis, () -> trigger.accept(input));
            trials.add(t);
        }
        return trials;
    }

    /** Convenience boolean oracle with the default super-linear threshold. */
    public static boolean sweep(int lo, int hi, long capMillis,
                                IntFunction<byte[]> generator,
                                java.util.function.Consumer<byte[]> trigger) {
        return isSuperLinear(runSweep(lo, hi, capMillis, generator, trigger), DEFAULT_MIN_DEGREE);
    }

    public static boolean isSuperLinear(List<Trial> trials, double minDegree) {
        return GrowthClassifier.classify(trials).isSuperLinear(minDegree);
    }

    /** Human-readable one-line verdict plus the trial table. */
    public static String report(List<Trial> trials) {
        GrowthClassifier.Classification c = GrowthClassifier.classify(trials);
        StringBuilder sb = new StringBuilder();
        sb.append("verdict: ").append(c)
          .append("  -> ").append(c.isSuperLinear(DEFAULT_MIN_DEGREE) ? "SUPER-LINEAR (DoS candidate)" : "not super-linear")
          .append('\n');
        for (Trial t : trials) sb.append("  ").append(t).append('\n');
        return sb.toString();
    }
}
