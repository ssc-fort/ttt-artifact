package io.github.ssc_fort.experiments.jsonschema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * JSON Schema workloads for the <b>networknt json-schema-validator</b>. The generators are the
 * shared {@link SchemaGenerators}; the trigger builds the schema and validates the instance with
 * {@code com.networknt.schema} (Jackson-based).
 */
public final class JsonSchemaWorkloads {

    private JsonSchemaWorkloads() {}

    private static final ObjectMapper OM = new ObjectMapper();
    private static final JsonSchemaFactory FACTORY =
            JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);

    public static String libraryLabel() { return "com.networknt:json-schema-validator:1.5.4"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(w("recursive-ref", "recursive $ref validation (JsonSchema.validate recursion)",
                "01-recursive-ref", SchemaGenerators::recursiveRef));
        ws.add(w("nested-anyof", "nested anyOf combinatorial exploration (2^n)",
                "02-nested-anyof", SchemaGenerators::nestedAnyOf));
        ws.add(w("deep-nested", "deeply nested schema+instance (validation recursion)",
                "03-deep-nested", SchemaGenerators::deepNested));
        ws.add(w("redos", "ReDoS via catastrophic 'pattern' regex",
                "04-redos-pattern", SchemaGenerators::redosPattern));
        ws.add(w("flat", "linear control", "_controls", SchemaGenerators::flat));
        return ws;
    }

    private static Workload w(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "json"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) throws Exception {
                JsonNode env = OM.readTree(input);
                JsonSchema schema = FACTORY.getSchema(env.get("schema"));
                schema.validate(env.get("instance"));   // returns validation messages
            }
        };
    }
}
