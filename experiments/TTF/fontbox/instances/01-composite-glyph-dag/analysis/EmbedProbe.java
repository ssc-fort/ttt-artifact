import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;

/**
 * Does the composite-glyph DAG reach fontbox through the realistic vector -- a PDF with the font
 * embedded, consumed by PDFBox? Builds the PDF, then renders it.
 */
public class EmbedProbe {

    public static void main(String[] args) throws Exception {
        File ttf = new File(args[0]);
        boolean renderOnly = args.length > 1 && args[1].equals("render");

        // ---- build: embed the font, draw one glyph ----
        long t0 = System.nanoTime();
        byte[] pdf;
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            PDFont font;
            try (FileInputStream in = new FileInputStream(ttf)) {
                font = PDType0Font.load(doc, in, false);   // false = do NOT subset
            }
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(font, 12);
                cs.showText("A");
                cs.endText();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            pdf = out.toByteArray();
        }
        double buildSec = (System.nanoTime() - t0) / 1e9;
        System.out.printf("ttf=%,dB -> pdf=%,dB  build=%.3fs%n", ttf.length(), pdf.length, buildSec);
        if (!renderOnly) return;

        // ---- consume: render, which resolves glyph outlines ----
        long t1 = System.nanoTime();
        String result = "ok";
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            new PDFRenderer(doc).renderImageWithDPI(0, 72);
        } catch (StackOverflowError e) {
            result = "StackOverflowError";
        } catch (OutOfMemoryError e) {
            result = "OutOfMemoryError";
        } catch (Throwable e) {
            result = e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage());
        }
        System.out.printf("   render=%.3fs  %s%n", (System.nanoTime() - t1) / 1e9, result);
    }
}
