package io.github.ssc_fort.ttt.harness;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Deterministic calibration of the growth-curve oracle: build trials with a known cost/size
 * relationship (no timing involved) and assert the classification and the super-linear verdict.
 * These mirror the in-repo {@code HarnessDemo} calibration but as fast, stable unit tests.
 */
class GrowthOracleTest {

    /** cost = size^p over sizes 1..k (a clean power law). */
    private static List<Trial> powerLaw(double p, int k) {
        List<Trial> ts = new ArrayList<>();
        for (int n = 1; n <= k; n++) {
            long size = n;
            long cost = Math.max(1, Math.round(Math.pow(n, p)));
            ts.add(new Trial(n, size, cost, false, 0));
        }
        return ts;
    }

    /** cost = 2^n, size = n (exponential in size). */
    private static List<Trial> exponential(int k) {
        List<Trial> ts = new ArrayList<>();
        for (int n = 1; n <= k; n++) ts.add(new Trial(n, n, 1L << n, false, 0));
        return ts;
    }

    @Test
    void linearIsNotSuperLinear() {
        GrowthClassifier.Classification c = GrowthClassifier.classify(powerLaw(1.0, 12));
        assertEquals(GrowthClassifier.Kind.LINEAR, c.kind);
        assertFalse(c.isSuperLinear(1.5));
    }

    @Test
    void quadraticIsPolynomialDegreeTwo() {
        GrowthClassifier.Classification c = GrowthClassifier.classify(powerLaw(2.0, 12));
        assertEquals(GrowthClassifier.Kind.POLYNOMIAL, c.kind);
        assertEquals(2.0, c.degree, 0.05);
        assertTrue(c.isSuperLinear(1.5));
    }

    @Test
    void exponentialIsDetected() {
        GrowthClassifier.Classification c = GrowthClassifier.classify(exponential(16));
        assertEquals(GrowthClassifier.Kind.EXPONENTIAL, c.kind);
        assertTrue(c.isSuperLinear(1.5));
    }

    @Test
    void censoringImpliesBlowUp() {
        // finite up to n=6, then cut off at the cap -> right-censored blow-up witness
        List<Trial> ts = new ArrayList<>();
        for (int n = 1; n <= 6; n++) ts.add(new Trial(n, n, n, false, 1));
        ts.add(new Trial(7, 7, 999_999, true, 2000));
        GrowthClassifier.Classification c = GrowthClassifier.classify(ts);
        assertEquals(GrowthClassifier.Kind.BLOWUP, c.kind);
        assertTrue(MetamorphicOracle.isSuperLinear(ts, 1.5));
    }

    @Test
    void boundedRunnerCensorsARunawayTask() {
        // a task that would run far longer than the cap must be reported censored
        BoundedRunner.Outcome o = BoundedRunner.run(100, () -> {
            long x = 0;
            for (long i = 0; i < Long.MAX_VALUE && !Thread.currentThread().isInterrupted(); i++) x += i;
            if (x == 42) CostProbe.hit();
        });
        assertTrue(o.censored, "runaway task should be censored");
        assertTrue(o.blewUp());
    }
}
