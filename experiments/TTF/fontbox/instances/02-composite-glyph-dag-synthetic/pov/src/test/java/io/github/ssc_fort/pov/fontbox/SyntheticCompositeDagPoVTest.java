package io.github.ssc_fort.pov.fontbox;

import org.apache.fontbox.ttf.GlyphDescription;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Shared-node composite-glyph DAG -> GlyfCompositeDescript point-accessor recursion PoV (fontbox).
 * xshady convention: passes IFF outline resolution blows up.
 *
 * <p>The graph is built from the TTT analysis finding alone — no TTF file, no format knowledge.
 * See {@code ../../result-summary.md}.
 */
class SyntheticCompositeDagPoVTest {

    private static final long CAP_MILLIS = 8_000;
    private static final int SHALLOW = 1, DEEP_MAX = 16, STEP = 1;

    @Test
    void sharedCompositeGlyphResolves() {
        Assumptions.assumeTrue(present("org.apache.fontbox.ttf.GlyfCompositeDescript"), "fontbox not present");
        assertTrue(!blowsUp(Main.generate(SHALLOW), CAP_MILLIS), "a shallow graph must be handled fast");
        for (int n = SHALLOW + STEP; n <= DEEP_MAX; n += STEP) if (blowsUp(Main.generate(n), CAP_MILLIS)) return;
        fail("no blow-up up to depth " + DEEP_MAX + ": not a DoS here (fontbox 3.0.8)");
    }

    /**
     * A depth is a blow-up if resolution does not finish inside the cap, or dies with
     * StackOverflowError / OutOfMemoryError. Ordinary exceptions count as "handled".
     */
    private static boolean blowsUp(GlyphDescription root, long capMillis) {
        final boolean[] finished = {false};
        Thread t = new Thread(() -> {
            try { Main.consume(root); finished[0] = true; }
            catch (StackOverflowError | OutOfMemoryError e) { }
            catch (Throwable e) { finished[0] = true; }
        }, "fontbox");
        t.setDaemon(true); t.start();
        try { t.join(capMillis); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        return t.isAlive() || !finished[0];
    }

    private static boolean present(String cn) {
        try { Class.forName(cn); return true; } catch (ClassNotFoundException e) { return false; }
    }
}
