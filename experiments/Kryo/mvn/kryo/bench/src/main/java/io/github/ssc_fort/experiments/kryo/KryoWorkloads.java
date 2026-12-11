package io.github.ssc_fort.experiments.kryo;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Kryo workloads. Generators are the shared {@link KryoGenerators}; the trigger deserializes the
 * crafted payload with {@code Kryo.readClassAndObject} — the entry point that drives Kryo's
 * recursive collection/map/field serializers (or, for the bomb, the recursive HashSet.hashCode()).
 */
public final class KryoWorkloads {

    private KryoWorkloads() {}

    public static String libraryLabel() { return "com.esotericsoftware:kryo:5.6.2"; }

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(read("nested-collection", "deeply nested List -> CollectionSerializer.read recursion",
                "01-nested-collection", KryoGenerators::nestedCollection));
        ws.add(read("nested-map", "deeply nested Map -> MapSerializer.read recursion",
                "02-nested-map", KryoGenerators::nestedMap));
        ws.add(read("object-chain", "self-referential Node chain -> FieldSerializer.read recursion",
                "03-object-chain", KryoGenerators::objectChain));
        ws.add(read("hashset-bomb", "SerialDoS HashSet bomb -> recursive HashSet.hashCode() on read",
                "04-hashset-bomb", KryoGenerators::hashSetBomb));
        ws.add(read("flat", "linear control (n integers)", "_controls", KryoGenerators::flat));
        return ws;
    }

    private static Workload read(String name, String targets, String dir, IntFunction<byte[]> gen) {
        return new Workload() {
            public String name() { return name; }
            public String targets() { return targets; }
            public String instanceDir() { return dir; }
            public String inputExtension() { return "kryo"; }
            public byte[] generate(int depth) { return gen.apply(Math.max(1, depth)); }
            public void trigger(byte[] input) {
                Kryo kryo = KryoGenerators.newKryo();
                try (Input in = new Input(input)) {
                    kryo.readClassAndObject(in);
                }
            }
        };
    }
}
