package io.github.ssc_fort.ttt.harness;

import io.github.ssc_fort.ttt.samples.SerialDos;

import java.util.ArrayList;
import java.util.List;

/**
 * Calibrates and demonstrates the growth-curve oracle against known-answer workloads:
 * synthetic linear / quadratic / exponential cost, a censoring case, and the real
 * {@link SerialDos} bomb measured by wall-clock time. Run with:
 * {@code java -cp target/classes io.github.ssc_fort.ttt.harness.HarnessDemo}
 */
public final class HarnessDemo {

    // ---- synthetic systems-under-test that drive CostProbe deterministically ----

    private static void expWork(int d) {                 // 2^(d+1)-1 hits (unless interrupted)
        if (Thread.currentThread().isInterrupted()) return;
        CostProbe.hit();
        if (d > 0) { expWork(d - 1); expWork(d - 1); }
    }

    private static void quadWork(int n) {                // n^2 hits
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) CostProbe.hit();
    }

    private static void linWork(int n) {                 // n hits
        for (int i = 0; i < n; i++) CostProbe.hit();
    }

    private static List<Trial> sweep(int lo, int hi, long cap, java.util.function.IntConsumer work) {
        List<Trial> ts = new ArrayList<>();
        for (int n = lo; n <= hi; n++) {
            final int nn = n;
            ts.add(BoundedRunner.trial(n, /*size proxy*/ n, cap, () -> work.accept(nn)));
        }
        return ts;
    }

    private static void show(String name, List<Trial> trials, String expected) {
        GrowthClassifier.Classification c = GrowthClassifier.classify(trials);
        System.out.printf("%-28s %-46s expected: %s%n", name, c, expected);
    }

    public static void main(String[] args) {
        System.out.println("=== growth-oracle calibration (known answers) ===");
        show("linear cost",      sweep(1, 40, 2000, HarnessDemo::linWork),  "LINEAR (not super-linear)");
        show("quadratic cost",   sweep(1, 40, 2000, HarnessDemo::quadWork), "POLYNOMIAL degree ~2 (super-linear)");
        show("exponential cost", sweep(1, 20, 2000, HarnessDemo::expWork),  "EXPONENTIAL (super-linear)");
        show("exp + tight cap",  sweep(1, 30,   50, HarnessDemo::expWork),  "BLOWUP via censoring (super-linear)");

        // Real JDK structure with NO deterministic probe (can't instrument java.util.HashSet):
        // fine-grained wall-clock is noisy at small n, so the robust signal is CENSORING under a
        // cap -> BLOWUP. This is why the design prefers the probe / censoring over curve-fitting
        // raw time (docs/AUTOMATION_STRATEGY.md §6).
        List<Trial> serial = new ArrayList<>();
        for (int n = 2; n <= 27; n++) {
            final int nn = n;
            long size;
            try { size = SerialDos.payloadSize(nn); } catch (Exception e) { size = nn; }
            serial.add(BoundedRunner.trial(n, size, 200, () -> SerialDos.build(nn).hashCode()));
        }
        show("SerialDos (time+censoring)", serial, "BLOWUP via censoring (super-linear)");

        System.out.println("\n=== detail: exponential sweep ===");
        System.out.print(MetamorphicOracle.report(sweep(1, 18, 2000, HarnessDemo::expWork)));
    }
}
