package io.github.ssc_fort.experiments.jsonld;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised JSON-LD generators {@code g(n)} for the titanium-json-ld experiment. Every
 * input is plain JSON text (a JSON-LD document), so <b>no library is needed to generate</b> — the
 * trigger (titanium's {@code JsonLd.expand}/{@code frame}) is where the recursive traversal runs.
 *
 * <p>Each generator encodes one candidate amplifier from results/JSONLD-CANDIDATES.md.
 */
public final class JsonLdGenerators {

    private JsonLdGenerators() {}

    private static final String IRI = "http://ex.org/";

    // ---- 01: deeply nested node objects -> expansion recursion (stack) ----
    /** {@code {"http://ex.org/p":{"http://ex.org/p":{ ... "v" ... }}}} nested n deep. */
    public static byte[] nestedNodeExpansion(int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) sb.append("{\"").append(IRI).append("p\":");
        sb.append("\"v\"");
        for (int i = 0; i < depth; i++) sb.append("}");
        return utf8(sb);
    }

    // ---- 02: property-scoped @context nested n deep -> context processing recursion ----
    /** A term {@code p} whose definition carries a scoped @context that again defines {@code p}
     *  with a scoped @context, n levels deep; the body nests {@code p} to the same depth. */
    public static byte[] nestedScopedContexts(int depth) {
        // nested scoped-context term definition, built inside-out
        String ctxInner = "{\"@id\":\"" + IRI + "p\"}";
        for (int i = 0; i < depth; i++) {
            ctxInner = "{\"@id\":\"" + IRI + "p\",\"@context\":{\"p\":" + ctxInner + "}}";
        }
        // body: p nested `depth` more levels ending in "v"
        String val = "\"v\"";
        for (int i = 0; i < depth; i++) val = "{\"p\":" + val + "}";
        return utf8("{\"@context\":{\"p\":" + ctxInner + "},\"p\":" + val + "}");
    }

    // ---- 03: term-definition prefix chain t0 -> t1 -> ... -> IRI (recursive term definition) ----
    /** {@code {"@context":{"t0":"t1:","t1":"t2:",...,"tN":"http://ex.org/"}, "t0:x":"v"}}. Defining
     *  {@code t0} recursively defines {@code t1..tN}. */
    public static byte[] termDefinitionChain(int depth) {
        StringBuilder ctx = new StringBuilder("{");
        for (int i = 0; i < depth; i++) {
            ctx.append("\"t").append(i).append("\":\"t").append(i + 1).append(":\",");
        }
        ctx.append("\"t").append(depth).append("\":\"").append(IRI).append("\"}");
        return utf8(new StringBuilder()
                .append("{\"@context\":").append(ctx).append(",")
                .append("\"t0:x\":\"v\"}"));
    }

    // ---- 04: framing over a cyclic node graph (many-to-many) ----
    /** A @graph of n nodes n0->n1->...->n(k)->n0 (cycle) via a typed "next" link. */
    public static byte[] framingCycleInput(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        sb.append("{\"@context\":{\"next\":{\"@id\":\"").append(IRI).append("next\",\"@type\":\"@id\"}},")
          .append("\"@graph\":[");
        for (int i = 0; i < n; i++) {
            int next = (i + 1) % n;                       // n(k) -> n0 closes the cycle
            if (i > 0) sb.append(",");
            sb.append("{\"@id\":\"").append(IRI).append("n").append(i).append("\",")
              .append("\"next\":\"").append(IRI).append("n").append(next).append("\"}");
        }
        sb.append("]}");
        return utf8(sb);
    }

    /** Frame that recursively embeds via "next" — traverses the cyclic graph. */
    public static byte[] framingFrame() {
        return utf8(new StringBuilder()
                .append("{\"@context\":{\"next\":{\"@id\":\"").append(IRI).append("next\",\"@type\":\"@id\"}},")
                .append("\"@id\":\"").append(IRI).append("n0\",")
                .append("\"next\":{\"@embed\":\"@always\"}}"));
    }

    // ---- control: n sibling properties, no nesting (linear) ----
    public static byte[] flatDocument(int n) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(IRI).append("p").append(i).append("\":\"v\"");
        }
        sb.append("}");
        return utf8(sb);
    }

    private static byte[] utf8(CharSequence s) { return s.toString().getBytes(StandardCharsets.UTF_8); }

    /** Standalone: write one sample of each generator (depth given) into the dir arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-node-" + n + ".jsonld"), nestedNodeExpansion(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "scoped-context-" + n + ".jsonld"), nestedScopedContexts(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "term-chain-" + n + ".jsonld"), termDefinitionChain(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "framing-cycle-" + n + ".jsonld"), framingCycleInput(n));
        System.out.println("wrote 4 samples at depth " + n + " to " + dir);
    }
}
