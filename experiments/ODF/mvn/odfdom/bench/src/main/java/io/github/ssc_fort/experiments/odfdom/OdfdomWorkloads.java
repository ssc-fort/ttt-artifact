package io.github.ssc_fort.experiments.odfdom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** TTT-instance workloads for org.odftoolkit:odfdom-java. */
public final class OdfdomWorkloads {

    private OdfdomWorkloads() {}

    public static String libraryLabel() { return "org.odftoolkit:odfdom-java:0.12.0"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(wl("nested-list", "deeply nested <text:list> -> content DOM parser recursion", "01-nested-list", OdfdomGenerators::nestedList));
        ws.add(wl("nested-section", "deeply nested <text:section> -> content DOM parser recursion", "02-nested-section", OdfdomGenerators::nestedSection));
        ws.add(wl("nested-span", "deeply nested <text:span> -> content DOM parser recursion", "03-nested-span", OdfdomGenerators::nestedSpan));
        ws.add(wl("wide-paragraphs", "many flat <text:p> -> width, not depth (discriminator)", "04-wide-paragraphs", OdfdomGenerators::wideParagraphs));
        ws.add(wl("flat", "linear control", "_controls", OdfdomGenerators::flat));
        return ws;
    }

    private static Workload wl(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "odt"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
        org.odftoolkit.odfdom.doc.OdfDocument d =
                org.odftoolkit.odfdom.doc.OdfDocument.loadDocument(new java.io.ByteArrayInputStream(input));
        d.getContentDom();   // force parse of content.xml
        d.close();
            }
        };
    }
}
