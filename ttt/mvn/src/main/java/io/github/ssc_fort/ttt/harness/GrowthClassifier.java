package io.github.ssc_fort.ttt.harness;

import java.util.ArrayList;
import java.util.List;

/**
 * The metamorphic growth-curve oracle (docs/AUTOMATION_STRATEGY.md §7). Given a sweep of trials
 * over increasing depth, it classifies how the cost grows <em>as a function of input size</em> —
 * the format-agnostic way to state "cost grows super-linearly while size grows linearly".
 *
 * <p>Decision procedure:
 * <ol>
 *   <li>If a trial was <b>censored</b> (hit the cap / exhausted stack or heap) while a
 *       smaller-depth trial finished, that is decisive blow-up evidence → {@code BLOWUP}.</li>
 *   <li>Otherwise fit two models of cost vs. size by least squares:
 *       a power law (log cost vs. log size; slope = polynomial degree) and an exponential
 *       (log cost vs. size). The better-fitting, higher-order model wins.</li>
 * </ol>
 * No absolute time threshold is used, so the verdict is hardware-independent.
 */
public final class GrowthClassifier {

    public enum Kind { LINEAR, POLYNOMIAL, EXPONENTIAL, BLOWUP, INCONCLUSIVE }

    public static final class Classification {
        public final Kind kind;
        public final double degree;   // power-law exponent (polynomial degree)
        public final double r2;       // R^2 of the winning fit
        public final String detail;

        Classification(Kind kind, double degree, double r2, String detail) {
            this.kind = kind; this.degree = degree; this.r2 = r2; this.detail = detail;
        }

        /** True if cost grows faster than the input — the DoS-relevant condition. */
        public boolean isSuperLinear(double minDegree) {
            switch (kind) {
                case BLOWUP:
                case EXPONENTIAL: return true;
                case POLYNOMIAL:  return degree >= minDegree;
                default:          return false;
            }
        }

        @Override public String toString() {
            return String.format("%s (%s, R2=%.3f)", kind, detail, r2);
        }
    }

    // thresholds (documented, tunable)
    private static final double SUPERLINEAR_SLOPE = 1.30; // power-law degree above this = super-linear
    private static final double LINEAR_LO = 0.70, LINEAR_HI = 1.30;
    private static final double GOOD_FIT = 0.95;
    private static final int MIN_POINTS = 4;

    private GrowthClassifier() {}

    public static Classification classify(List<Trial> trials) {
        // (1) censoring: blow-up if something was cut off while a smaller depth finished
        boolean anyFiniteSmall = false, anyCensored = false;
        int minCensoredN = Integer.MAX_VALUE, maxFiniteN = Integer.MIN_VALUE;
        for (Trial t : trials) {
            if (t.censored) { anyCensored = true; minCensoredN = Math.min(minCensoredN, t.n); }
            else { anyFiniteSmall = true; maxFiniteN = Math.max(maxFiniteN, t.n); }
        }
        if (anyCensored && anyFiniteSmall && minCensoredN > lowestN(trials)) {
            return new Classification(Kind.BLOWUP, Double.POSITIVE_INFINITY, 1.0,
                    "cost hit the cap at n=" + minCensoredN + " while smaller depths finished");
        }

        // (2) fit cost vs size on the finite points
        List<double[]> pts = new ArrayList<>();  // {size, cost}
        for (Trial t : trials) {
            if (!t.censored && t.size > 0 && t.cost > 0) pts.add(new double[]{t.size, t.cost});
        }
        if (pts.size() < MIN_POINTS) {
            return new Classification(Kind.INCONCLUSIVE, Double.NaN, Double.NaN,
                    "only " + pts.size() + " usable points");
        }

        double[] logSize = new double[pts.size()];
        double[] logCost = new double[pts.size()];
        double[] size    = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) {
            size[i]    = pts.get(i)[0];
            logSize[i] = Math.log(pts.get(i)[0]);
            logCost[i] = Math.log(pts.get(i)[1]);
        }

        Fit powerLaw = leastSquares(logSize, logCost);     // log cost = a + degree*log size
        Fit exponential = leastSquares(size, logCost);      // log cost = a + k*size

        // exponential wins if it fits at least as well and better than a mild power law
        if (exponential.r2 >= GOOD_FIT && exponential.slope > 0
                && exponential.r2 >= powerLaw.r2) {
            return new Classification(Kind.EXPONENTIAL, Double.POSITIVE_INFINITY, exponential.r2,
                    String.format("log cost linear in size, k=%.3g", exponential.slope));
        }
        if (powerLaw.r2 >= GOOD_FIT && powerLaw.slope >= SUPERLINEAR_SLOPE) {
            return new Classification(Kind.POLYNOMIAL, powerLaw.slope, powerLaw.r2,
                    String.format("cost ~ size^%.2f", powerLaw.slope));
        }
        if (powerLaw.slope >= LINEAR_LO && powerLaw.slope <= LINEAR_HI) {
            return new Classification(Kind.LINEAR, powerLaw.slope, powerLaw.r2,
                    String.format("cost ~ size^%.2f", powerLaw.slope));
        }
        return new Classification(Kind.INCONCLUSIVE, powerLaw.slope, powerLaw.r2,
                String.format("power-law degree %.2f, R2=%.3f", powerLaw.slope, powerLaw.r2));
    }

    private static int lowestN(List<Trial> trials) {
        int lo = Integer.MAX_VALUE;
        for (Trial t : trials) lo = Math.min(lo, t.n);
        return lo;
    }

    // ---- ordinary least squares ----
    private static final class Fit { final double slope, intercept, r2;
        Fit(double s, double i, double r) { slope = s; intercept = i; r2 = r; } }

    private static Fit leastSquares(double[] x, double[] y) {
        int n = x.length;
        double sx = 0, sy = 0, sxx = 0, sxy = 0, syy = 0;
        for (int i = 0; i < n; i++) {
            sx += x[i]; sy += y[i]; sxx += x[i] * x[i]; sxy += x[i] * y[i]; syy += y[i] * y[i];
        }
        double denom = n * sxx - sx * sx;
        double slope = denom == 0 ? 0 : (n * sxy - sx * sy) / denom;
        double intercept = (sy - slope * sx) / n;
        double rNum = n * sxy - sx * sy;
        double rDen = Math.sqrt((n * sxx - sx * sx) * (n * syy - sy * sy));
        double r = rDen == 0 ? 0 : rNum / rDen;
        return new Fit(slope, intercept, r * r);
    }
}
