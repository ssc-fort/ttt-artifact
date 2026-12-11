package io.github.ssc_fort.experiments.cbor;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for com.fasterxml.jackson.dataformat:jackson-dataformat-cbor. Generators are the shared
 * CborGenerators; the trigger runs the library on the generated input.
 */
public final class CborWorkloads {

    private CborWorkloads() {}

    public static String libraryLabel() { return "com.fasterxml.jackson.dataformat:jackson-dataformat-cbor:2.11.0"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-array", "deeply nested CBOR arrays -> tree-building recursion", "01-nested-array", CborGenerators::nestedArray));
        ws.add(wl("nested-map", "deeply nested CBOR maps -> tree-building recursion", "02-nested-map", CborGenerators::nestedMap));
        ws.add(wl("big-length-string", "byte string with huge declared length -> eager allocation (CVE-2020-28491)", "03-big-length-string", CborGenerators::bigLengthString));
        ws.add(wl("flat-array", "one flat CBOR array of n ints -> width, not depth (discriminator)", "04-flat-array", CborGenerators::flatArray));
        ws.add(wl("flat", "linear control", "_controls", CborGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "cbor"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
        new com.fasterxml.jackson.databind.ObjectMapper(new com.fasterxml.jackson.dataformat.cbor.CBORFactory()).readTree(input);
            }
        };
    }
}
