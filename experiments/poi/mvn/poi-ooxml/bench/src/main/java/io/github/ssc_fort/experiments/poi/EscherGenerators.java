package io.github.ssc_fort.experiments.poi;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Crafts a raw Escher record blob for the Escher-record-tree TTT instance (instance 05): {@code n}
 * nested {@code EscherContainerRecord}s. POI's {@code DefaultEscherRecordFactory} parses such a
 * blob recursively ({@code EscherContainerRecord.fillFields} descends into child records), so deep
 * nesting drives the recursion and can exhaust the stack.
 *
 * <p>Escher record header (8 bytes, little-endian): {@code options} (u16; a record is a
 * <b>container</b> iff {@code options & 0x000F == 0x000F}), {@code recordId} (u16), and
 * {@code length} (u32) = number of data bytes after the header. A container's data is the
 * concatenation of its child records; here each container holds exactly the next one, with an
 * empty container at the bottom.
 *
 * <p>Pure JDK; no POI needed to generate. The blob is what POI's ddf parser consumes.
 */
public final class EscherGenerators {

    private EscherGenerators() {}

    private static final short OPT_CONTAINER = 0x000F;   // version nibble F => container
    private static final short SPGR_CONTAINER = (short) 0xF003;

    /** {@code depth} nested containers wrapping an innermost empty container. */
    public static byte[] nestedContainers(int depth) {
        if (depth < 0) depth = 0;
        byte[] blob = record(OPT_CONTAINER, SPGR_CONTAINER, new byte[0]);   // innermost empty container
        for (int i = 0; i < depth; i++) {
            blob = record(OPT_CONTAINER, SPGR_CONTAINER, blob);              // wrap one more level
        }
        return blob;
    }

    private static byte[] record(short options, short recordId, byte[] data) {
        byte[] out = new byte[8 + data.length];
        ByteBuffer b = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort(options);
        b.putShort(recordId);
        b.putInt(data.length);
        System.arraycopy(data, 0, out, 8, data.length);
        return out;
    }

    /** Structural self-check: count nesting depth by walking the container headers. */
    public static int nestingDepth(byte[] blob) {
        int depth = 0, off = 0;
        while (off + 8 <= blob.length) {
            ByteBuffer b = ByteBuffer.wrap(blob, off, 8).order(ByteOrder.LITTLE_ENDIAN);
            short options = b.getShort();
            b.getShort(); // recordId
            long len = b.getInt() & 0xFFFFFFFFL;
            boolean container = (options & 0x000F) == 0x000F;
            if (!container || len == 0) break;
            depth++;
            off += 8;      // descend into the (single) child at the start of this container's data
        }
        return depth;
    }

    /** Standalone: write escher-nested-<n>.dat into the directory given as arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 8;
        byte[] data = nestedContainers(n);
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "escher-nested-" + n + ".dat"), data);
        System.out.println("escher-nested(" + n + ") = " + data.length + " bytes, parsed depth = " + nestingDepth(data));
    }
}
