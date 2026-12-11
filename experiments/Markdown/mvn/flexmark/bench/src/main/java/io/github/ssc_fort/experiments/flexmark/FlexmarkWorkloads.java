package io.github.ssc_fort.experiments.flexmark;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * TTT-instance workloads for com.vladsch.flexmark:flexmark. Generators are the shared
 * FlexmarkGenerators; the trigger runs the library on the generated input.
 */
public final class FlexmarkWorkloads {

    private FlexmarkWorkloads() {}

    public static String libraryLabel() { return "com.vladsch.flexmark:flexmark:0.64.8"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-blockquote", "deeply nested blockquote -> block parser recursion", "01-nested-blockquote", FlexmarkGenerators::nestedBlockquote));
        ws.add(wl("nested-brackets", "deeply nested [ ] -> inline link parsing backtracking (quadratic)", "02-nested-brackets", FlexmarkGenerators::nestedBrackets));
        ws.add(wl("nested-emphasis", "many emphasis delimiters -> delimiter-stack processing (quadratic)", "03-nested-emphasis", FlexmarkGenerators::nestedEmphasis));
        ws.add(wl("wide-paragraphs", "many flat paragraphs -> width, not depth (discriminator)", "04-wide-paragraphs", FlexmarkGenerators::wideParagraphs));
        ws.add(wl("flat", "linear control", "_controls", FlexmarkGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "md"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                String s = new String(input, StandardCharsets.UTF_8);
        com.vladsch.flexmark.parser.Parser.builder().build().parse(s);
            }
        };
    }
}
