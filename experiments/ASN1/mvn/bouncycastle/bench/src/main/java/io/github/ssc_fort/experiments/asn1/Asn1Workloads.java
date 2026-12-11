package io.github.ssc_fort.experiments.asn1;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.bouncycastle:bcprov-jdk18on. Generators are the shared
 * Asn1Generators; the trigger runs the library on the generated input.
 */
public final class Asn1Workloads {

    private Asn1Workloads() {}

    public static String libraryLabel() { return "org.bouncycastle:bcprov-jdk18on:1.80"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-sequence", "deeply nested SEQUENCE -> DER parser recursion", "01-nested-sequence", Asn1Generators::nestedSequence));
        ws.add(wl("nested-set", "deeply nested SET -> DER parser recursion", "02-nested-set", Asn1Generators::nestedSet));
        ws.add(wl("nested-tagged", "deeply nested context-tag [0] -> DER parser recursion", "03-nested-tagged", Asn1Generators::nestedTagged));
        ws.add(wl("flat-sequence", "one SEQUENCE of n INTEGERs -> width, not depth (discriminator)", "04-flat-sequence", Asn1Generators::flatSequence));
        ws.add(wl("flat", "linear control", "_controls", Asn1Generators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "der"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
        org.bouncycastle.asn1.ASN1Primitive.fromByteArray(input);
            }
        };
    }
}
