package io.github.ssc_fort.ttt.harness;

/**
 * Runs a system-under-test (a parse of {@code g(n)}) under a hard runtime cap
 * (docs/AUTOMATION_STRATEGY.md §8). Returns whether the trial was cut off (censored), the
 * elapsed time, the {@link CostProbe} work count, and any Throwable.
 *
 * <p>A {@link StackOverflowError} or {@link OutOfMemoryError} is caught and reported as a
 * blow-up witness (the nested-merge YAML kind exhausts the stack; the shared-set kind exhausts
 * CPU/heap). A trial that exceeds the cap is marked {@code censored}: its true cost is at least
 * the returned count.
 *
 * <p><b>Limitation.</b> This in-process runner cannot forcibly stop a runaway CPU loop that never
 * hits a safepoint (interrupts are cooperative). For adversarial, genuinely non-terminating
 * targets, run each trial in a forked JVM with {@code -Xmx} and an OS timeout; this class is the
 * fast in-process path used for terminating-but-expensive trials and calibration.
 */
public final class BoundedRunner {

    /** Result of a single bounded execution. */
    public static final class Outcome {
        public final boolean censored;      // exceeded the cap (still running when we gave up)
        public final long elapsedMillis;
        public final long elapsedNanos;     // finer-grained timing (less quantisation noise)
        public final long probeCount;       // CostProbe work observed
        public final Throwable error;       // StackOverflowError/OutOfMemoryError/... or null

        Outcome(boolean censored, long elapsedMillis, long elapsedNanos, long probeCount, Throwable error) {
            this.censored = censored;
            this.elapsedMillis = elapsedMillis;
            this.elapsedNanos = elapsedNanos;
            this.probeCount = probeCount;
            this.error = error;
        }

        /** True if this run is evidence of blow-up: censored, or stack/heap exhausted. */
        public boolean blewUp() {
            return censored
                    || error instanceof StackOverflowError
                    || error instanceof OutOfMemoryError;
        }
    }

    private BoundedRunner() {}

    /** Run {@code sut} with a {@code capMillis} deadline. {@code sut} should drive {@link CostProbe}. */
    public static Outcome run(long capMillis, Runnable sut) {
        CostProbe.reset();
        final Throwable[] err = new Throwable[1];
        Thread worker = new Thread(() -> {
            try {
                sut.run();
            } catch (Throwable t) {          // capture SOF/OOM/etc. as a signal, not a crash
                err[0] = t;
            }
        }, "ttt-sut");
        worker.setDaemon(true);

        long t0 = System.nanoTime();
        worker.start();
        try {
            worker.join(capMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        long nanos = System.nanoTime() - t0;
        boolean censored = worker.isAlive();
        if (censored) {
            worker.interrupt();              // best-effort; cooperative only
        }
        long elapsedMillis = censored ? capMillis : Math.round(nanos / 1_000_000.0);
        long elapsedNanos = censored ? capMillis * 1_000_000L : nanos;
        return new Outcome(censored, elapsedMillis, elapsedNanos, CostProbe.count(), censored ? null : err[0]);
    }

    /**
     * Convenience: run {@code sut} for depth {@code n} over an input of {@code size} bytes,
     * choosing the work-count as the trial cost (falling back to elapsed millis when no probe
     * fired, so time-only targets still yield a curve).
     */
    public static Trial trial(int n, long size, long capMillis, Runnable sut) {
        Outcome o = run(capMillis, sut);
        // primary cost = deterministic work count; fall back to (fine-grained) time when no
        // probe fired, so time-only targets still yield a usable curve.
        long cost = o.probeCount > 0 ? o.probeCount : Math.max(1, o.elapsedNanos);
        boolean censored = o.blewUp();
        return new Trial(n, size, cost, censored, o.elapsedMillis);
    }
}
