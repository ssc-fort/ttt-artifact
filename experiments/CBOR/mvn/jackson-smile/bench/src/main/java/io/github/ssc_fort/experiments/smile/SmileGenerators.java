package io.github.ssc_fort.experiments.smile;

/**
 * Depth-parameterised Smile input generators g(n). Each builds a graph iteratively and serializes it
 * with Jackson Smile (real shared-string back-references); the trigger deserializes it.
 */
public final class SmileGenerators {

    private SmileGenerators() {}
    static final int NEST_STEP = 500, BREF_STEP = 100_000, FLAT_STEP = 100_000;

    static final com.fasterxml.jackson.databind.ObjectMapper MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper(newFactory());

    static com.fasterxml.jackson.dataformat.smile.SmileFactory newFactory() {
        com.fasterxml.jackson.dataformat.smile.SmileFactory f = new com.fasterxml.jackson.dataformat.smile.SmileFactory();
        f.enable(com.fasterxml.jackson.dataformat.smile.SmileGenerator.Feature.CHECK_SHARED_NAMES);
        f.enable(com.fasterxml.jackson.dataformat.smile.SmileGenerator.Feature.CHECK_SHARED_STRING_VALUES);
        return f;
    }

    /** Serialize on a writer thread with a 1 GB stack, so a deep WRITE does not overflow (read is the vector). */
    static byte[] serializeDeep(Object graph) {
        final byte[][] out = new byte[1][];
        final Throwable[] err = new Throwable[1];
        Thread t = new Thread(null, () -> {
            try { out[0] = MAPPER.writeValueAsBytes(graph); }
            catch (Throwable e) { err[0] = e; }
        }, "smile-writer", 1L << 30);
        t.start();
        try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (err[0] instanceof RuntimeException) throw (RuntimeException) err[0];
        if (err[0] != null) throw new RuntimeException(err[0]);
        return out[0];
    }

    // 01-nested-array: deeply nested Smile arrays -> tree-building recursion
    public static byte[] nestedArray(int depth) {
        int n = Math.max(1, depth) * NEST_STEP;
        Object cur = Integer.valueOf(0);
        for (int i = 0; i < n; i++) { java.util.List<Object> a = new java.util.ArrayList<>(1); a.add(cur); cur = a; }
        return serializeDeep(cur);
    }

    // 02-nested-object: deeply nested Smile objects -> tree-building recursion
    public static byte[] nestedObject(int depth) {
        int n = Math.max(1, depth) * NEST_STEP;
        Object cur = Integer.valueOf(0);
        for (int i = 0; i < n; i++) { java.util.Map<String, Object> m = new java.util.LinkedHashMap<>(); m.put("a", cur); cur = m; }
        return serializeDeep(cur);
    }

    // 03-shared-string-backrefs: shared-string back-references -> small stream expands to many materialized nodes
    public static byte[] sharedStringBackrefs(int depth) {
        int n = Math.max(1, depth) * BREF_STEP;
        java.util.List<Object> list = new java.util.ArrayList<>();
        String shared = "smile-shared-string-value-used-for-backreference-amplification";
        for (int i = 0; i < n; i++) list.add(shared);
        return serializeDeep(list);
    }

    // 04-flat-array: one flat Smile array of n ints -> width, not depth (discriminator)
    public static byte[] flatArray(int depth) {
        int n = Math.max(1, depth) * FLAT_STEP;
        java.util.List<Object> list = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) list.add(Integer.valueOf(i));
        return serializeDeep(list);
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        return serializeDeep(Integer.valueOf(0));
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-array-" + n + ".smile"), nestedArray(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-object-" + n + ".smile"), nestedObject(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "shared-string-backrefs-" + n + ".smile"), sharedStringBackrefs(n));
        System.out.println("wrote samples at depth " + n);
    }
}
