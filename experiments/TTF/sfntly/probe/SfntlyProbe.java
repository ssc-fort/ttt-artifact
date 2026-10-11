import com.google.typography.font.sfntly.Font;
import com.google.typography.font.sfntly.FontFactory;
import com.google.typography.font.sfntly.Tag;
import com.google.typography.font.sfntly.table.core.CMap;
import com.google.typography.font.sfntly.table.core.CMapTable;
import com.google.typography.font.sfntly.table.truetype.CompositeGlyph;
import com.google.typography.font.sfntly.table.truetype.Glyph;
import com.google.typography.font.sfntly.table.truetype.GlyphTable;
import com.google.typography.font.sfntly.table.truetype.LocaTable;
import com.google.typography.font.tools.sfnttool.GlyphCoverage;
import com.google.typography.font.tools.subsetter.RenumberingSubsetter;
import com.google.typography.font.tools.subsetter.Subsetter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Runs the composite-glyph DAG payloads (the family that confirms the fontbox 3.0.8 DoS)
 * against every sfntly code path that walks composite glyph components.
 */
public class SfntlyProbe {

  static final long TIMEOUT_SEC = 60;
  static ExecutorService pool = Executors.newCachedThreadPool(r -> {
    Thread t = new Thread(r);
    t.setDaemon(true);
    return t;
  });

  record Outcome(String status, double seconds, String detail) {}

  static Outcome timed(Callable<String> c) {
    long t0 = System.nanoTime();
    Future<String> f = pool.submit(c);
    try {
      String detail = f.get(TIMEOUT_SEC, TimeUnit.SECONDS);
      return new Outcome("ok", (System.nanoTime() - t0) / 1e9, detail);
    } catch (java.util.concurrent.TimeoutException e) {
      f.cancel(true);
      return new Outcome("TIMEOUT", TIMEOUT_SEC, ">" + TIMEOUT_SEC + "s");
    } catch (Exception e) {
      Throwable cause = e.getCause() == null ? e : e.getCause();
      return new Outcome(cause.getClass().getSimpleName(),
          (System.nanoTime() - t0) / 1e9, String.valueOf(cause.getMessage()));
    }
  }

  public static void main(String[] args) throws Exception {
    File dir = new File(args[0]);
    String[] order = {
      "circular.ttf", "dag_N5_L2.ttf", "dag_N5_L3.ttf", "dag_N5_L4.ttf", "dag_N10_L3.ttf",
      "dag_N5_L5.ttf", "dag_N10_L4.ttf", "dag_N5_L6.ttf", "dag_N20_L4.ttf",
      "dag_N20_L5.ttf", "dag_N50_L4.ttf", "dag_N50_L5.ttf"
    };
    boolean anyKnown = false;
    for (String n : order) if (new File(dir, n).exists()) anyKnown = true;
    if (!anyKnown) {
      File[] found = dir.listFiles((d, n) -> n.endsWith(".ttf"));
      java.util.Arrays.sort(found, java.util.Comparator.comparingLong(File::length));
      order = new String[found.length];
      for (int i = 0; i < found.length; i++) order[i] = found[i].getName();
    }

    System.out.printf("%-16s %8s  %-26s %-26s %-26s %-26s%n",
        "payload", "bytes", "parse", "GlyphCoverage closure", "full subset (Renumbering)",
        "SFLint duplicate-check");
    System.out.println("-".repeat(140));

    for (String name : order) {
      File f = new File(dir, name);
      if (!f.exists()) continue;
      byte[] bytes = Files.readAllBytes(f.toPath());

      final Font[] holder = new Font[1];
      Outcome parse = timed(() -> {
        Font[] fonts = FontFactory.getInstance().loadFonts(bytes);
        holder[0] = fonts[0];
        LocaTable loca = fonts[0].getTable(Tag.loca);
        return loca.numGlyphs() + " glyphs";
      });

      Outcome coverage = new Outcome("skip", 0, "-");
      Outcome subset = new Outcome("skip", 0, "-");
      Outcome lint = new Outcome("skip", 0, "-");

      if (holder[0] != null) {
        Font font = holder[0];
        coverage = timed(() -> {
          List<Integer> cov = GlyphCoverage.getGlyphCoverage(font, "A");
          return cov.size() + " gids";
        });
        subset = timed(() -> {
          Font fresh = FontFactory.getInstance().loadFonts(bytes)[0];
          FontFactory ff = FontFactory.getInstance();
          Subsetter s = new RenumberingSubsetter(fresh, ff);
          List<CMapTable.CMapId> ids = new ArrayList<>();
          ids.add(CMapTable.CMapId.WINDOWS_BMP);
          s.setCMaps(ids, 1);
          s.setGlyphs(GlyphCoverage.getGlyphCoverage(fresh, "A"));
          Set<Integer> rm = new HashSet<>();
          for (int t : new int[]{Tag.GDEF, Tag.GPOS, Tag.GSUB, Tag.kern, Tag.hdmx,
                                 Tag.vmtx, Tag.VDMX, Tag.LTSH, Tag.DSIG, Tag.vhea}) rm.add(t);
          s.setRemoveTables(rm);
          Font out = s.subset().build();
          ByteArrayOutputStream bos = new ByteArrayOutputStream();
          ff.serializeFont(out, bos);
          return bos.size() + " B out";
        });
        lint = timed(() -> lintAllGlyphs(font));
      }

      System.out.printf("%-16s %8d  %-26s %-26s %-26s %-26s%n",
          name, bytes.length, fmt(parse), fmt(coverage), fmt(subset), fmt(lint));
    }
    pool.shutdownNow();
  }

  static String fmt(Outcome o) {
    if (o.status().equals("skip")) return "-";
    if (o.status().equals("ok")) return String.format("%.3fs (%s)", o.seconds(), o.detail());
    return String.format("%s @%.1fs", o.status(), o.seconds());
  }

  /** Mirrors SFLint.lintAllGlyphs / lintCompositeGlyph, the O(k^2) duplicate-reference check. */
  static String lintAllGlyphs(Font font) {
    final int VAR_FLAGS = CompositeGlyph.FLAG_WE_HAVE_A_SCALE
        | CompositeGlyph.FLAG_WE_HAVE_AN_X_AND_Y_SCALE
        | CompositeGlyph.FLAG_WE_HAVE_A_TWO_BY_TWO;
    final int MASK = ~(CompositeGlyph.FLAG_MORE_COMPONENTS
        | CompositeGlyph.FLAG_WE_HAVE_INSTRUCTIONS
        | CompositeGlyph.FLAG_USE_MY_METRICS);
    LocaTable loca = font.getTable(Tag.loca);
    GlyphTable glyf = font.getTable(Tag.glyf);
    long comparisons = 0;
    int problems = 0;
    for (int gid = 0; gid < loca.numGlyphs(); gid++) {
      Glyph g = glyf.glyph(loca.glyphOffset(gid), loca.glyphLength(gid));
      if (g == null || g.glyphType() != Glyph.GlyphType.Composite) continue;
      CompositeGlyph cg = (CompositeGlyph) g;
      for (int i = 0; i < cg.numGlyphs(); i++) {
        if ((cg.flags(i) & VAR_FLAGS) != 0) continue;
        for (int j = 0; j < i; j++) {
          comparisons++;
          if ((cg.flags(i) & MASK) == (cg.flags(j) & MASK)
              && cg.glyphIndex(i) == cg.glyphIndex(j)
              && cg.argument1(i) == cg.argument1(j)
              && cg.argument2(i) == cg.argument2(j)) {
            problems++;
          }
        }
      }
    }
    return comparisons + " cmp/" + problems + " dup";
  }
}
