package io.github.ssc_fort.pov.fontbox;

import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.io.RandomAccessReadBuffer;

/**
 * Standalone runner for the fontbox composite-glyph-DAG PoV (org.apache.pdfbox:fontbox). TTT:
 * Topology = {@code Composite[cont=GlyfCompositeDescript, comp=GlyphDescription, field=descriptions,
 * kind=COLLECTION]}; Traversal = {@code GlyfCompositeDescript.<init> / resolve() / initDescriptions};
 * Trigger = both reported reachable from {@code getPath}
 * ({@code getPath -> getGlyph -> getGlyph -> getGlyphData -> initData -> <init>}) in
 * {@code experiments/TTF/mvn/fontbox/results/ttt-analysis.txt}.
 *
 * <p>Each level mints a TrueType font whose composite glyph names the same component FANOUT times,
 * nested {@code depth} deep. Naming the same child more than once is legal OpenType — that is how
 * stacked diacritics are built — so the graph is an acyclic DAG and
 * {@code GlyfCompositeDescript.beingResolved}, which only stops true re-entrancy, never fires.
 * fontbox expands the outline per path rather than per node, so a font linear in (FANOUT, depth)
 * costs FANOUT^depth to resolve.
 *
 * <p>The font's own {@code maxp.maxComponentDepth} is the only cap on this path and it bounds
 * <em>depth</em>, not breadth; the payload declares its true depth and never approaches it.
 *
 * <p>Escalates depth from the smallest generated input, consuming each, until one of three failure
 * conditions ends the run: (1) StackOverflowError, (2) OutOfMemoryError -- NOT caught, they crash
 * the JVM; or (3) the {@link #TIMEOUT_MILLIS} deadline -- a watchdog prints "timeout reached".
 * Run: mvn -q compile exec:java
 */
public final class Main {

    public static final long TIMEOUT_MILLIS = 60_000; // one minute

    /** Components per composite glyph (N). Cost is N^depth; the file grows ~8 bytes per component. */
    static final int FANOUT = 5;

    /** Contours in the leaf glyph — held at 1 so depth is the only axis this instance varies. */
    static final int SQUARES = 1;

    private Main() {}

    static volatile int curLevel = 0;
    static volatile String errType = null;     // FQN of the FIRST caught exception
    static volatile int errLevel = 0;          // level at which it was first seen
    static volatile String errPhase = null;    // "generation" or "consumption"
    static volatile String errStack = null;    // bounded stacktrace of the first caught exception
    static volatile boolean anySuccess = false;

    // a stacktrace bounded to 30 frames (+ cause head) so a deep-recursion trace can never flood the
    // log or be shredded by run-all-povs' tail cap.
    static String boundedStack(Throwable t) {
        StringBuilder sb = new StringBuilder(String.valueOf(t));
        StackTraceElement[] st = t.getStackTrace();
        int lim = Math.min(st.length, 30);
        for (int i = 0; i < lim; i++) sb.append("\n\tat ").append(st[i]);
        if (st.length > lim) sb.append("\n\t... ").append(st.length - lim).append(" more frame(s)");
        Throwable c = t.getCause();
        if (c != null) sb.append("\nCaused by: ").append(c);
        return sb.toString();
    }

    static void recordError(String phase, int level, Throwable e) {   // remember the FIRST exception
        if (errType == null) { errType = e.getClass().getName(); errLevel = level; errPhase = phase; errStack = boundedStack(e); }
    }

    // re-emitted at the very end so it survives run-all-povs's tail cap: the reached level, the first
    // exception's bounded stacktrace, and a classifier line (`other error:` if nothing consumed
    // cleanly, else `note:`).
    static void reportEndState() {
        System.out.println("reached level " + curLevel);
        if (errType != null) {
            System.out.println("--- other exception stacktrace started here --- ");
            System.out.println("at input level " + errLevel + " (" + errPhase + ")");
            System.out.println(errStack);
            System.out.println("--- other exception stacktrace ends here --- ");
            if (!anySuccess)
                System.out.println("other error: " + errType + " (first seen at level " + errLevel + ", " + errPhase + ")");
            else
                System.out.println("note: " + errType + " first seen at level " + errLevel + " (" + errPhase + "); earlier level(s) consumed cleanly");
        }
        System.out.flush();
    }

    public static void main(String[] args) {
        // allocation-free hard kill: dies at TIMEOUT+3s even if the watchdog's println can't allocate
        Thread killer = new Thread(() -> {
            try { Thread.sleep(TIMEOUT_MILLIS + 3_000L); } catch (InterruptedException e) { return; }
            Runtime.getRuntime().halt(3);
        }, "killer");
        killer.setDaemon(true); killer.start();

        Thread watchdog = new Thread(() -> {
            try { Thread.sleep(TIMEOUT_MILLIS); } catch (InterruptedException e) { return; }
            System.out.println("timeout reached"); reportEndState();
            System.out.flush();
            Runtime.getRuntime().halt(3);
        }, "timeout");
        watchdog.setDaemon(true); watchdog.start();

        // print the FQN (+ bounded stack) of an uncaught SOF/OOM so it survives the tail cap
        Thread.setDefaultUncaughtExceptionHandler((thr, t) -> {
            System.out.println("terminal exception: " + t.getClass().getName());
            System.out.println(boundedStack(t));
            System.out.flush();
        });

        java.util.Set<String> reportedExceptions = new java.util.HashSet<>();
        for (int depth = 1; ; depth++) {
            curLevel = depth;
            System.out.printf("input at level %,d started%n", depth); System.out.flush();   // INVARIANT A
            String phase = "generation";
            try {                                                                            // INVARIANT B
                long beforeGeneration = System.nanoTime();
                byte[] input = generate(depth);
                long afterGeneration = System.nanoTime();
                phase = "consumption";
                consume(input);
                anySuccess = true;
                long afterConsumption = System.nanoTime();
                System.out.printf("input at level %,d is %,d bytes, generated in %,dms and consumed in %,dms%n",
                        depth, input.length,
                        (afterGeneration - beforeGeneration) / 1000,
                        (afterConsumption - afterGeneration) / 1000);
            } catch (Exception e) {
                recordError(phase, depth, e);
                if (reportedExceptions.add(e.getClass().getName())) {
                    System.out.println("--- other exception stacktrace started here --- ");
                    System.out.println("at input level " + depth + " (" + phase + ")");
                    System.out.println(boundedStack(e));
                    System.out.println("--- other exception stacktrace ends here --- ");
                    System.out.flush();
                }
            }
        }
    }

    /** A TrueType font whose composite-glyph chain is {@code depth} deep with FANOUT components per level. */
    static byte[] generate(int depth) {
        return TtfGen.dag(FANOUT, depth, SQUARES);
    }

    /**
     * Resolve the top composite glyph's outline through the public API. {@code getPath(String)} is
     * the trigger the analysis names; "uni0041" is the glyph the payload maps to 'A'. fontbox reads
     * glyphs lazily, so parsing alone costs nothing — asking for an outline is the whole surface.
     */
    static void consume(byte[] input) throws Exception {
        try (TrueTypeFont font = new TTFParser().parse(new RandomAccessReadBuffer(input))) {
            font.getPath("uni0041");
        }
    }
}
