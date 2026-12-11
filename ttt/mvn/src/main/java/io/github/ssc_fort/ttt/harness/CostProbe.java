package io.github.ssc_fort.ttt.harness;

import java.util.concurrent.atomic.AtomicLong;

/**
 * A process-wide, deterministic <em>work counter</em> — the primary fitness signal of the
 * automation loop (see docs/AUTOMATION_STRATEGY.md §6).
 *
 * <p>Unlike wall-clock time or heap size, an invocation count is exact, reproducible and
 * machine-independent, which makes it both a stable search gradient and a non-flaky oracle. The
 * idea is to increment it once per entry to the <em>traversal method</em> that the TTT analysis
 * identified as the vulnerability (e.g. {@code COSParser.checkPagesDictionary},
 * {@code SVGOMElement.getCascadedXMLBase}, SnakeYAML's merge handling).
 *
 * <p>For a real library the increment is injected by a Java agent (e.g. ByteBuddy/AspectJ) that
 * advises the analysis-selected method with a call to {@link #hit()} — no source changes to the
 * library. For self-contained calibration fixtures the traversal calls {@link #hit()} directly.
 */
public final class CostProbe {

    private static final AtomicLong COUNTER = new AtomicLong();

    private CostProbe() {}

    /** Record one entry into the traversal method. Cheap and thread-safe. */
    public static void hit() { COUNTER.incrementAndGet(); }

    /** Current work count. */
    public static long count() { return COUNTER.get(); }

    /** Reset before a trial. */
    public static void reset() { COUNTER.set(0); }

    /** Convenience: reset, run {@code body}, return the work performed. */
    public static long measure(Runnable body) {
        reset();
        body.run();
        return count();
    }
}
