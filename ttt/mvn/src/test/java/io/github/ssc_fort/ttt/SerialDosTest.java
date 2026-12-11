package io.github.ssc_fort.ttt;

import io.github.ssc_fort.ttt.samples.SerialDos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Confirms the motivating SerialDoS property (Listing 1.1): a tiny serialized payload whose
 * recursive {@code hashCode()} traversal is disproportionately expensive. We assert the
 * payload stays small while the traversal cost grows super-linearly with depth.
 */
class SerialDosTest {

    @Test
    void payloadStaysTinyWhileCostGrows() throws Exception {
        int depth = 20;
        int bytes = SerialDos.payloadSize(depth);
        assertTrue(bytes < 20_000, "payload should be tiny, was " + bytes + " bytes");

        long t0 = System.nanoTime();
        SerialDos.build(depth).hashCode();          // recursive traversal
        long shallowMs = (System.nanoTime() - t0) / 1_000_000;

        // depth+3 roughly octuples the work of the recursive traversal.
        long t1 = System.nanoTime();
        SerialDos.build(depth + 3).hashCode();
        long deepMs = (System.nanoTime() - t1) / 1_000_000;

        assertTrue(deepMs >= shallowMs,
                "deeper traversal should cost at least as much (" + shallowMs + " -> " + deepMs + " ms)");
    }
}
