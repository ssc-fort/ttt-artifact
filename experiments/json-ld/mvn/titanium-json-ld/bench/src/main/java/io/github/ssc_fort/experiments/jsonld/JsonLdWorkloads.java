package io.github.ssc_fort.experiments.jsonld;

import com.apicatalog.jsonld.JsonLd;
import com.apicatalog.jsonld.document.JsonDocument;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The set of TTT-instance workloads for titanium-json-ld. Each pairs a depth-parameterised
 * JSON-LD generator {@code g(n)} with the titanium trigger that exercises the corresponding
 * recursive traversal (expansion or framing).
 */
public final class JsonLdWorkloads {

    private JsonLdWorkloads() {}

    private static final byte[] FRAME = JsonLdGenerators.framingFrame();

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(nestedNode());       // 01 deep node objects -> expansion recursion
        ws.add(scopedContext());    // 02 nested scoped @context -> context processing recursion
        ws.add(termChain());        // 03 term-definition prefix chain -> recursive term definition
        ws.add(framingCycle());     // 04 cyclic graph + frame -> framing traversal (many-to-many)
        ws.add(flatControl());      // linear control
        return ws;
    }

    private static Workload expandWorkload(String name, String targets, String dir,
                                           java.util.function.IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "jsonld"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                JsonLd.expand(JsonDocument.of(new ByteArrayInputStream(input))).get();
            }
        };
    }

    private static Workload nestedNode() {
        return expandWorkload("nested-node", "node-object expansion (ExpansionProcessor recursion)",
                "01-nested-node-expansion", JsonLdGenerators::nestedNodeExpansion);
    }

    private static Workload scopedContext() {
        return expandWorkload("scoped-context", "scoped @context processing (ContextProcessor recursion)",
                "02-nested-scoped-contexts", JsonLdGenerators::nestedScopedContexts);
    }

    private static Workload termChain() {
        return expandWorkload("term-chain", "recursive term definition (createTermDefinition chain)",
                "03-term-definition-chain", JsonLdGenerators::termDefinitionChain);
    }

    private static Workload framingCycle() {
        return new Workload() {
            public String name() { return "framing-cycle"; }
            public String targets() { return "framing over a cyclic node graph (FramingProcessor)"; }
            public String instanceDir() { return "04-framing-cycle"; }
            public String inputExtension() { return "jsonld"; }
            public byte[] generate(int depth) { return JsonLdGenerators.framingCycleInput(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                JsonLd.frame(JsonDocument.of(new ByteArrayInputStream(input)),
                             JsonDocument.of(new ByteArrayInputStream(FRAME))).get();
            }
        };
    }

    private static Workload flatControl() {
        return expandWorkload("flat", "linear control (n sibling properties)",
                "_controls", JsonLdGenerators::flatDocument);
    }
}
