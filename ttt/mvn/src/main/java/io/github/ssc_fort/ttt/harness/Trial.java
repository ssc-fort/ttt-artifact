package io.github.ssc_fort.ttt.harness;

/**
 * One measurement of the harness: for a given depth {@code n}, the input size, the observed
 * cost, whether the trial was cut off by the runtime cap ({@code censored}), and the elapsed
 * wall-clock time. A censored trial means the true cost is {@code >= cost} — a right-censored
 * data point (docs/AUTOMATION_STRATEGY.md §8), which is strong evidence of blow-up.
 */
public final class Trial {

    public final int n;
    public final long size;      // bytes of the input g(n)
    public final long cost;      // work proxy (or a lower bound, if censored)
    public final boolean censored;
    public final long elapsedMillis;

    public Trial(int n, long size, long cost, boolean censored, long elapsedMillis) {
        this.n = n;
        this.size = size;
        this.cost = cost;
        this.censored = censored;
        this.elapsedMillis = elapsedMillis;
    }

    @Override
    public String toString() {
        return String.format("n=%-3d size=%-9d cost=%-12d %s (%d ms)",
                n, size, cost, censored ? "CENSORED" : "ok", elapsedMillis);
    }
}
