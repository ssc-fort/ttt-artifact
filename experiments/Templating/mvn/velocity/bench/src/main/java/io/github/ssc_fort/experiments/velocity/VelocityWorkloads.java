package io.github.ssc_fort.experiments.velocity;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.apache.velocity:velocity-engine-core. Generators are the shared
 * VelocityGenerators; the trigger runs the library on the generated text.
 */
public final class VelocityWorkloads {

    private VelocityWorkloads() {}
    static final org.apache.velocity.app.VelocityEngine VE = newVe();
    static org.apache.velocity.app.VelocityEngine newVe() {
        org.apache.velocity.app.VelocityEngine e = new org.apache.velocity.app.VelocityEngine();
        e.init();
        return e;
    }

    public static String libraryLabel() { return "org.apache.velocity:velocity-engine-core:2.3"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-if", "deeply nested #if -> template parser recursion", "01-nested-if", VelocityGenerators::nestedIf));
        ws.add(wl("nested-foreach", "deeply nested #foreach -> template parser recursion", "02-nested-foreach", VelocityGenerators::nestedForeach));
        ws.add(wl("nested-parens", "deeply nested ( ) in a condition -> expression parser recursion", "03-nested-parens", VelocityGenerators::nestedParens));
        ws.add(wl("recursive-macro", "self-recursive #macro -> velocimacro.max.depth cap (discriminator)", "04-recursive-macro", VelocityGenerators::recursiveMacro));
        ws.add(wl("flat", "linear control", "_controls", VelocityGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "vm"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        VE.evaluate(new org.apache.velocity.VelocityContext(), new java.io.StringWriter(), "t", s);
            }
        };
    }
}
