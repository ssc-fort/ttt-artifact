package io.github.ssc_fort.experiments.jsonschema;

import org.everit.json.schema.Schema;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * JSON Schema workloads for the <b>erosb everit-json-schema</b> validator. The generators are the
 * shared {@link SchemaGenerators}; the trigger loads the schema and validates the instance with
 * {@code org.everit.json.schema}.
 */
public final class JsonSchemaWorkloads {

    private JsonSchemaWorkloads() {}

    public static String libraryLabel() { return "com.github.erosb:everit-json-schema:1.14.6"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(w("recursive-ref", "recursive $ref validation (Schema.validate recursion)",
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
            public void trigger(byte[] input) {
                JSONObject env = new JSONObject(new JSONTokener(new ByteArrayInputStream(input)));
                Schema schema = SchemaLoader.load(env.getJSONObject("schema"));
                schema.validate(env.get("instance"));   // throws ValidationException on mismatch (controlled)
            }
        };
    }
}
