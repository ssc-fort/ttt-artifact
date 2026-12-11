package io.github.ssc_fort.experiments.smile;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** TTT-instance workloads for com.fasterxml.jackson.dataformat:jackson-dataformat-smile. Generators are the shared SmileGenerators. */
public final class SmileWorkloads {

    private SmileWorkloads() {}

    static final com.fasterxml.jackson.databind.ObjectMapper MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper(new com.fasterxml.jackson.dataformat.smile.SmileFactory());

    public static String libraryLabel() { return "com.fasterxml.jackson.dataformat:jackson-dataformat-smile:2.11.0"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-array", "deeply nested Smile arrays -> tree-building recursion", "01-nested-array", SmileGenerators::nestedArray));
        ws.add(wl("nested-object", "deeply nested Smile objects -> tree-building recursion", "02-nested-object", SmileGenerators::nestedObject));
        ws.add(wl("shared-string-backrefs", "shared-string back-references -> small stream expands to many materialized nodes", "03-shared-string-backrefs", SmileGenerators::sharedStringBackrefs));
        ws.add(wl("flat-array", "one flat Smile array of n ints -> width, not depth (discriminator)", "04-flat-array", SmileGenerators::flatArray));
        ws.add(wl("flat", "linear control", "_controls", SmileGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "smile"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception { MAPPER.readTree(input); }
        };
    }
}
