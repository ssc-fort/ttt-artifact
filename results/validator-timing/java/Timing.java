package anon.pov.jsonschema;

// Times the PoV's own generate/consume per level, counting a thrown exception as a completed consume.
public class Timing {
    public static void main(String[] a) throws Exception {
        String label = a[0];
        long start = System.nanoTime();
        for (int n = 1; ; n++) {
            byte[] data = Main.generate(n);
            String outcome = "ok";
            long t0 = System.nanoTime();
            try { Main.consume(data); }
            catch (StackOverflowError e) { outcome = "StackOverflowError"; }
            catch (Exception e) { outcome = e.getClass().getSimpleName(); }
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("%s\t%d\t%d\t%.2f\t%s%n", label, n, data.length, ms, outcome);
            if (outcome.equals("StackOverflowError") || ms > 10_000 || (System.nanoTime() - start) / 1e9 > 60) break;
        }
    }
}
