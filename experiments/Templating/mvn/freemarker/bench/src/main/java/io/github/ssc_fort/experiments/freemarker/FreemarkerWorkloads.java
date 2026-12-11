package io.github.ssc_fort.experiments.freemarker;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for org.freemarker:freemarker. Generators are the shared
 * FreemarkerGenerators; the trigger runs the library on the generated text.
 */
public final class FreemarkerWorkloads {

    private FreemarkerWorkloads() {}
    static final freemarker.template.Configuration CFG = newCfg();
    static freemarker.template.Configuration newCfg() {
        freemarker.template.Configuration c =
            new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_32);
        c.setNumberFormat("computer");
        return c;
    }

    public static String libraryLabel() { return "org.freemarker:freemarker:2.3.32"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-directives", "deeply nested <#if> -> template parser recursion", "01-nested-directives", FreemarkerGenerators::nestedDirectives));
        ws.add(wl("nested-interpolation", "deeply nested ${(((...)))} -> expression parser recursion", "02-nested-interpolation", FreemarkerGenerators::nestedInterpolation));
        ws.add(wl("recursive-macro", "self-recursive macro -> runtime recursion (no depth bound)", "03-recursive-macro", FreemarkerGenerators::recursiveMacro));
        ws.add(wl("wide-interpolation", "many flat interpolations -> width, not depth (discriminator)", "04-wide-interpolation", FreemarkerGenerators::wideInterpolation));
        ws.add(wl("flat", "linear control", "_controls", FreemarkerGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "ftl"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        freemarker.template.Template t = new freemarker.template.Template("t", new java.io.StringReader(s), CFG);
        t.process(new java.util.HashMap<String, Object>(), new java.io.StringWriter());
            }
        };
    }
}
