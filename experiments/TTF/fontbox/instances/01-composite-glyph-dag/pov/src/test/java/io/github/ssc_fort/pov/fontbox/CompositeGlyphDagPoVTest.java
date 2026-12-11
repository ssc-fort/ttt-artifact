package io.github.ssc_fort.pov.fontbox;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Shared-component composite glyphs -> GlyphData.getPath() per-path expansion PoV (fontbox).
 * xshady convention: passes IFF outline resolution blows up.
 *
 * <p>Also asserts the control: {@code circular.ttf} must be handled fast, because fontbox does
 * carry a cycle guard ({@code beingResolved}). Cycle safe + DAG fatal is the finding.
 */
class CompositeGlyphDagPoVTest {

    private static final long CAP_MILLIS = 8_000;
    private static final int SHALLOW = 1, DEEP_MAX = Main.PAYLOADS.length, STEP = 1;

    @Test
    void sharedCompositeGlyphResolves() {
        Assumptions.assumeTrue(present("org.apache.fontbox.ttf.TTFParser"), "fontbox not present");
        // Control: fontbox DOES guard the cycle, so circular.ttf must be handled fast.
        assertTrue(!blowsUp(load("circular.ttf"), CAP_MILLIS), "the circular control must be guarded");
        assertTrue(!blowsUp(Main.generate(SHALLOW), CAP_MILLIS), "a shallow payload must be handled fast");
        for (int n = SHALLOW + STEP; n <= DEEP_MAX; n += STEP) if (blowsUp(Main.generate(n), CAP_MILLIS)) return;
        fail("no blow-up up to " + DEEP_MAX + " payloads: not a DoS here (fontbox 3.0.8)");
    }

    private static byte[] load(String name) {
        try (java.io.InputStream in = Main.class.getResourceAsStream("/payloads/" + name)) {
            if (in == null) throw new IllegalStateException("missing payload " + name);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean blowsUp(byte[] input, long capMillis) {
        final boolean[] finished = {false};
        Thread t = new Thread(() -> {
            try { Main.consume(input); finished[0] = true; }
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
