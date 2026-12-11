package io.github.ssc_fort.experiments.graphql;

import graphql.GraphQL;
import graphql.parser.Parser;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * GraphQL workloads for <b>graphql-java</b>. Generators are the shared {@link GraphQLGenerators};
 * the trigger is either {@code Parser.parse} (parse-time DoS classes) or {@code GraphQL.execute}
 * (validation/field-collection classes), against a minimal self-referential schema
 * {@code type Query { a: Query  b: String }}.
 */
public final class GraphQLWorkloads {

    private GraphQLWorkloads() {}

    private static final GraphQL GRAPHQL = buildGraphQL();

    private static GraphQL buildGraphQL() {
        String sdl = "type Query { a: Query  b: String }";
        TypeDefinitionRegistry reg = new SchemaParser().parse(sdl);
        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring().build();
        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(reg, wiring);
        return GraphQL.newGraphQL(schema).build();
    }

    public static String libraryLabel() { return "com.graphql-java:graphql-java:21.5"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(parseWorkload("nested-query", "deeply nested selection -> parser recursion (CVE-2023-28867)",
                "01-nested-query", GraphQLGenerators::nestedQuery));
        ws.add(execWorkload("nested-fragments", "nested fragments -> 2^n field expansion at validation",
                "02-nested-fragments", GraphQLGenerators::nestedFragments));
        ws.add(parseWorkload("directive-overload", "directive overload -> parse-time blow-up (CVE-2022-37734)",
                "03-directive-overload", GraphQLGenerators::directiveOverload));
        ws.add(execWorkload("fragment-cycle", "fragment cycle -> validator cycle detection",
                "04-fragment-cycle", GraphQLGenerators::fragmentCycle));
        ws.add(execWorkload("flat", "linear control (n aliased fields)", "_controls", GraphQLGenerators::flat));
        return ws;
    }

    private static Workload parseWorkload(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return workload(name, targets, dir, gen, true);
    }

    private static Workload execWorkload(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return workload(name, targets, dir, gen, false);
    }

    private static Workload workload(String name, String targets, String dir,
                                     IntFunction<byte[]> gen, boolean parseOnly) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "graphql"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) {
                String q = new String(input, StandardCharsets.UTF_8);
                if (parseOnly) Parser.parse(q);            // parse-time recursion / token blow-up
                else GRAPHQL.execute(q);                    // parse + validate (+ execute)
            }
        };
    }
}
