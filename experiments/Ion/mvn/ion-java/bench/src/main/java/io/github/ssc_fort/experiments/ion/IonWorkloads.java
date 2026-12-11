package io.github.ssc_fort.experiments.ion;

import com.amazon.ion.IonSystem;
import com.amazon.ion.system.IonSystemBuilder;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Ion workloads for <b>ion-java</b>. Generators are the shared {@link IonGenerators}; the trigger
 * loads the document into the {@code IonValue} model via {@code IonSystem.getLoader().load(...)} —
 * the DOM materialization path implicated by <b>CVE-2024-21634</b> (StackOverflow on deeply nested
 * Ion; fixed in 1.10.5).
 */
public final class IonWorkloads {

    private IonWorkloads() {}

    private static final IonSystem ION = IonSystemBuilder.standard().build();

    public static String libraryLabel() { return "com.amazon.ion:ion-java:1.9.5"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(load("nested-list", "deeply nested list -> loader/DOM recursion (CVE-2024-21634)",
                "01-nested-list", IonGenerators::nestedList));
        ws.add(load("nested-struct", "deeply nested struct -> loader/DOM recursion (CVE-2024-21634)",
                "02-nested-struct", IonGenerators::nestedStruct));
        ws.add(load("nested-sexp", "deeply nested s-expression -> loader/DOM recursion (CVE-2024-21634)",
                "03-nested-sexp", IonGenerators::nestedSexp));
        ws.add(load("wide-struct", "wide (non-nested) struct -> width not depth (discriminator)",
                "04-wide-struct", IonGenerators::wideStruct));
        ws.add(load("flat", "linear control (n sibling values)", "_controls", IonGenerators::flat));
        return ws;
    }

    private static Workload load(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "ion"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) {
                // Materialize into the IonValue model (DOM) — the path implicated by CVE-2024-21634.
                ION.getLoader().load(new String(input, StandardCharsets.UTF_8));
            }
        };
    }
}
