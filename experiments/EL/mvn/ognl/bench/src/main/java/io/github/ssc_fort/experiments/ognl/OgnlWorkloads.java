package io.github.ssc_fort.experiments.ognl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for ognl:ognl. Generators are the shared
 * OgnlGenerators; the trigger runs the library on the generated text.
 */
public final class OgnlWorkloads {

    private OgnlWorkloads() {}

    public static String libraryLabel() { return "ognl:ognl:3.4.6"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-parens", "deeply nested ( ) -> parser recursion", "01-nested-parens", OgnlGenerators::nestedParens));
        ws.add(wl("nested-list", "deeply nested list/array literal -> parser recursion", "02-nested-list", OgnlGenerators::nestedList));
        ws.add(wl("nested-arithmetic", "right-nested arithmetic -> parser recursion", "03-nested-arithmetic", OgnlGenerators::nestedArithmetic));
        ws.add(wl("flat-arithmetic", "flat left-associative arithmetic -> iterative (discriminator)", "04-flat-arithmetic", OgnlGenerators::flatArithmetic));
        ws.add(wl("flat", "linear control", "_controls", OgnlGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "ognl"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        ognl.Ognl.getValue(ognl.Ognl.parseExpression(s), new java.util.HashMap<String, Object>());
            }
        };
    }
}
