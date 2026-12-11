package io.github.ssc_fort.experiments.mvel;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.mvel:mvel2. Generators are the shared
 * MvelGenerators; the trigger runs the library on the generated text.
 */
public final class MvelWorkloads {

    private MvelWorkloads() {}

    public static String libraryLabel() { return "org.mvel:mvel2:2.5.2.Final"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-parens", "deeply nested ( ) -> parser recursion", "01-nested-parens", MvelGenerators::nestedParens));
        ws.add(wl("nested-list", "deeply nested list/array literal -> parser recursion", "02-nested-list", MvelGenerators::nestedList));
        ws.add(wl("nested-arithmetic", "right-nested arithmetic -> parser recursion", "03-nested-arithmetic", MvelGenerators::nestedArithmetic));
        ws.add(wl("flat-arithmetic", "flat left-associative arithmetic -> iterative (discriminator)", "04-flat-arithmetic", MvelGenerators::flatArithmetic));
        ws.add(wl("flat", "linear control", "_controls", MvelGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "mvel"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        org.mvel2.MVEL.eval(s);
            }
        };
    }
}
