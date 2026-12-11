package io.github.ssc_fort.experiments.odfdom;

/** Depth-parameterised odfdom-java ODF-package generators g(n). Pure construction; no library needed. */
public final class OdfdomGenerators {

    private OdfdomGenerators() {}

    // 01-nested-list: deeply nested <text:list> -> content DOM parser recursion
    public static byte[] nestedList(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("<text:p>x</text:p>");
        for (int i = 0; i < n; i++) { sb.insert(0, "<text:list><text:list-item>"); sb.append("</text:list-item></text:list>"); }
        return odf("application/vnd.oasis.opendocument.text", contentOdt(sb.toString()));
    }

    // 02-nested-section: deeply nested <text:section> -> content DOM parser recursion
    public static byte[] nestedSection(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("<text:section text:name=\"s\">");
        sb.append("<text:p>x</text:p>");
        for (int i = 0; i < n; i++) sb.append("</text:section>");
        return odf("application/vnd.oasis.opendocument.text", contentOdt(sb.toString()));
    }

    // 03-nested-span: deeply nested <text:span> -> content DOM parser recursion
    public static byte[] nestedSpan(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder("<text:p>");
        for (int i = 0; i < n; i++) sb.append("<text:span>");
        sb.append("x");
        for (int i = 0; i < n; i++) sb.append("</text:span>");
        sb.append("</text:p>");
        return odf("application/vnd.oasis.opendocument.text", contentOdt(sb.toString()));
    }

    // 04-wide-paragraphs: many flat <text:p> -> width, not depth (discriminator)
    public static byte[] wideParagraphs(int depth) {
        int n = Math.max(1, depth);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("<text:p>x</text:p>");
        return odf("application/vnd.oasis.opendocument.text", contentOdt(sb.toString()));
    }

    // control: linear baseline
    public static byte[] flat(int depth) {
        return odf("application/vnd.oasis.opendocument.text", contentOdt("<text:p>x</text:p>"));
    }

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : ".";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 6;
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-list-" + n + ".odt"), nestedList(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-section-" + n + ".odt"), nestedSection(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "nested-span-" + n + ".odt"), nestedSpan(n));
        java.nio.file.Files.write(java.nio.file.Paths.get(dir, "wide-paragraphs-" + n + ".odt"), wideParagraphs(n));
        System.out.println("wrote 4 samples at depth " + n);
    }

    static byte[] odf(String mimetype, String content) {
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(bos);
            byte[] mt = mimetype.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            java.util.zip.ZipEntry e = new java.util.zip.ZipEntry("mimetype");
            e.setMethod(java.util.zip.ZipEntry.STORED); e.setSize(mt.length);
            java.util.zip.CRC32 crc = new java.util.zip.CRC32(); crc.update(mt); e.setCrc(crc.getValue());
            z.putNextEntry(e); z.write(mt); z.closeEntry();
            z.putNextEntry(new java.util.zip.ZipEntry("content.xml"));
            z.write(content.getBytes(java.nio.charset.StandardCharsets.UTF_8)); z.closeEntry();
            z.putNextEntry(new java.util.zip.ZipEntry("META-INF/manifest.xml"));
            z.write(manifest(mimetype).getBytes(java.nio.charset.StandardCharsets.UTF_8)); z.closeEntry();
            z.close();
            return bos.toByteArray();
        } catch (java.io.IOException ex) { throw new RuntimeException(ex); }
    }
    static String manifest(String mt) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<manifest:manifest xmlns:manifest=\"urn:oasis:names:tc:opendocument:xmlns:manifest:1.0\" manifest:version=\"1.2\">"
            + "<manifest:file-entry manifest:full-path=\"/\" manifest:media-type=\"" + mt + "\"/>"
            + "<manifest:file-entry manifest:full-path=\"content.xml\" manifest:media-type=\"text/xml\"/>"
            + "</manifest:manifest>";
    }
    static String contentOdt(String body) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<office:document-content xmlns:office=\"urn:oasis:names:tc:opendocument:xmlns:office:1.0\""
            + " xmlns:text=\"urn:oasis:names:tc:opendocument:xmlns:text:1.0\""
            + " xmlns:draw=\"urn:oasis:names:tc:opendocument:xmlns:drawing:1.0\" office:version=\"1.2\">"
            + "<office:body><office:text>" + body + "</office:text></office:body></office:document-content>";
    }
    static String contentOds(String rows) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<office:document-content xmlns:office=\"urn:oasis:names:tc:opendocument:xmlns:office:1.0\""
            + " xmlns:table=\"urn:oasis:names:tc:opendocument:xmlns:table:1.0\""
            + " xmlns:text=\"urn:oasis:names:tc:opendocument:xmlns:text:1.0\" office:version=\"1.2\">"
            + "<office:body><office:spreadsheet><table:table table:name=\"Sheet1\">"
            + rows + "</table:table></office:spreadsheet></office:body></office:document-content>";
    }
}
