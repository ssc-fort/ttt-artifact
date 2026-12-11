package io.github.ssc_fort.experiments.asn1;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised bcprov-jdk18on input generators g(n). Each returns bytes, so no library is
 * needed to generate — the trigger (in Asn1Workloads) is where the recursive work runs.
 */
public final class Asn1Generators {

    private Asn1Generators() {}

    // 01-nested-sequence: deeply nested SEQUENCE -> DER parser recursion
    public static byte[] nestedSequence(int depth) {
        int n = Math.max(1, depth);
        byte[] b = new byte[]{(byte) 0x30, 0};
        for (int i = 1; i < n; i++) {
            int L = b.length;
            byte[] len;
            if (L < 128) len = new byte[]{(byte) L};
            else if (L < 256) len = new byte[]{(byte) 0x81, (byte) L};
            else if (L < 65536) len = new byte[]{(byte) 0x82, (byte) (L >> 8), (byte) L};
            else len = new byte[]{(byte) 0x83, (byte) (L >> 16), (byte) (L >> 8), (byte) L};
            byte[] nb = new byte[1 + len.length + L];
            nb[0] = (byte) 0x30;
            System.arraycopy(len, 0, nb, 1, len.length);
            System.arraycopy(b, 0, nb, 1 + len.length, L);
            b = nb;
        }
        return b;
    }

    // 02-nested-set: deeply nested SET -> DER parser recursion
    public static byte[] nestedSet(int depth) {
        int n = Math.max(1, depth);
        byte[] b = new byte[]{(byte) 0x31, 0};
        for (int i = 1; i < n; i++) {
            int L = b.length;
            byte[] len;
            if (L < 128) len = new byte[]{(byte) L};
            else if (L < 256) len = new byte[]{(byte) 0x81, (byte) L};
            else if (L < 65536) len = new byte[]{(byte) 0x82, (byte) (L >> 8), (byte) L};
            else len = new byte[]{(byte) 0x83, (byte) (L >> 16), (byte) (L >> 8), (byte) L};
            byte[] nb = new byte[1 + len.length + L];
            nb[0] = (byte) 0x31;
            System.arraycopy(len, 0, nb, 1, len.length);
            System.arraycopy(b, 0, nb, 1 + len.length, L);
            b = nb;
        }
        return b;
    }

    // 03-nested-tagged: deeply nested context-tag [0] -> DER parser recursion
    public static byte[] nestedTagged(int depth) {
        int n = Math.max(1, depth);
        byte[] b = new byte[]{(byte) 0xA0, 0};
        for (int i = 1; i < n; i++) {
            int L = b.length;
            byte[] len;
            if (L < 128) len = new byte[]{(byte) L};
            else if (L < 256) len = new byte[]{(byte) 0x81, (byte) L};
            else if (L < 65536) len = new byte[]{(byte) 0x82, (byte) (L >> 8), (byte) L};
            else len = new byte[]{(byte) 0x83, (byte) (L >> 16), (byte) (L >> 8), (byte) L};
            byte[] nb = new byte[1 + len.length + L];
            nb[0] = (byte) 0xA0;
            System.arraycopy(len, 0, nb, 1, len.length);
            System.arraycopy(b, 0, nb, 1 + len.length, L);
            b = nb;
        }
        return b;
    }

    // 04-flat-sequence: one SEQUENCE of n INTEGERs -> width, not depth (discriminator)
    public static byte[] flatSequence(int depth) {
        int n = Math.max(1, depth);
        byte[] elem = new byte[]{0x02, 0x01, 0x00};   // INTEGER 0
        int content = elem.length * n;
        byte[] len;
        if (content < 128) len = new byte[]{(byte) content};
        else if (content < 256) len = new byte[]{(byte) 0x81, (byte) content};
        else if (content < 65536) len = new byte[]{(byte) 0x82, (byte) (content >> 8), (byte) content};
        else len = new byte[]{(byte) 0x83, (byte) (content >> 16), (byte) (content >> 8), (byte) content};
        byte[] out = new byte[1 + len.length + content];
        out[0] = 0x30;
        System.arraycopy(len, 0, out, 1, len.length);
        for (int i = 0; i < n; i++) System.arraycopy(elem, 0, out, 1 + len.length + i * elem.length, elem.length);
        return out;
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        return new byte[]{(byte) 0x02,(byte) 0x01,(byte) 0x00};
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-sequence-" + n + ".der"), nestedSequence(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-set-" + n + ".der"), nestedSet(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-tagged-" + n + ".der"), nestedTagged(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "flat-sequence-" + n + ".der"), flatSequence(n));
        System.out.println("wrote 4 samples at depth " + n);
    }
}
