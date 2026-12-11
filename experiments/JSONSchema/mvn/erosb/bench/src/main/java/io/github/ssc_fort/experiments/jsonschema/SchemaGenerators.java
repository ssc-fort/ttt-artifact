package io.github.ssc_fort.experiments.jsonschema;

import java.nio.charset.StandardCharsets;

/**
 * Depth-parameterised JSON Schema generators {@code g(n)} for the JSON-Schema-validator experiments
 * (erosb / networknt). Each generator returns a JSON <b>envelope</b>
 * {@code {"schema": <schema>, "instance": <instance>}} — plain JSON, so no library is needed to
 * generate. The trigger splits the envelope, loads the schema and validates the instance.
 *
 * <p>Every generator keeps the <b>input size linear in n</b> (the metamorphic precondition): the
 * combinatorial {@code anyOf} case shares subschemas via {@code $ref} so the schema does not double
 * in size even though validation explores 2^n branches.
 */
public final class SchemaGenerators {

    private SchemaGenerators() {}

    private static byte[] envelope(String schema, String instance) {
        return ("{\"schema\":" + schema + ",\"instance\":" + instance + "}").getBytes(StandardCharsets.UTF_8);
    }

    // ---- 01: recursive $ref + n-deep instance -> validation recursion (stack) ----
    public static byte[] recursiveRef(int depth) {
        String schema = "{\"$ref\":\"#/$defs/node\",\"$defs\":{\"node\":{\"type\":\"object\","
                + "\"properties\":{\"next\":{\"$ref\":\"#/$defs/node\"}}}}}";
        StringBuilder inst = new StringBuilder("{}");
        for (int i = 0; i < depth; i++) inst = new StringBuilder("{\"next\":" + inst + "}");
        return envelope(schema, inst.toString());
    }

    // ---- 02: nested anyOf, subschemas shared via $ref (schema size O(n), 2^n validation) ----
    public static byte[] nestedAnyOf(int depth) {
        StringBuilder defs = new StringBuilder("\"l0\":{\"type\":\"integer\"}");
        for (int k = 1; k <= depth; k++) {
            defs.append(",\"l").append(k).append("\":{\"anyOf\":[")
                .append("{\"$ref\":\"#/$defs/l").append(k - 1).append("\"},")
                .append("{\"$ref\":\"#/$defs/l").append(k - 1).append("\"}]}");
        }
        String schema = "{\"$ref\":\"#/$defs/l" + depth + "\",\"$defs\":{" + defs + "}}";
        return envelope(schema, "\"x\"");   // a string fails every integer leaf -> full 2^n exploration
    }

    // ---- 03: deeply nested schema + matching instance -> validation recursion (stack) ----
    public static byte[] deepNested(int depth) {
        String schema = "{\"type\":\"string\"}";
        for (int i = 0; i < depth; i++)
            schema = "{\"type\":\"object\",\"properties\":{\"p\":" + schema + "}}";
        String inst = "\"v\"";
        for (int i = 0; i < depth; i++) inst = "{\"p\":" + inst + "}";
        return envelope(schema, inst);
    }

    // ---- 04: ReDoS via a catastrophic-backtracking pattern in the schema ----
    public static byte[] redosPattern(int length) {
        String schema = "{\"type\":\"string\",\"pattern\":\"^(a+)+$\"}";
        StringBuilder s = new StringBuilder("\"");
        for (int i = 0; i < length; i++) s.append('a');
        s.append("b\"");                    // trailing non-'a' forces exponential backtracking
        return envelope(schema, s.toString());
    }

    // ---- control: trivial schema + n-property instance (linear) ----
    public static byte[] flat(int n) {
        StringBuilder inst = new StringBuilder("{");
        for (int i = 0; i < n; i++) { if (i > 0) inst.append(","); inst.append("\"p").append(i).append("\":0"); }
        inst.append("}");
        return envelope("{\"type\":\"object\"}", inst.toString());
    }

    /** Standalone: write one sample of each generator (depth given) into the dir arg. */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "recursive-ref-" + n + ".json"), recursiveRef(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-anyof-" + n + ".json"), nestedAnyOf(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "deep-nested-" + n + ".json"), deepNested(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "redos-" + n + ".json"), redosPattern(n));
        System.out.println("wrote 4 samples at depth " + n + " to " + dir);
    }
}
