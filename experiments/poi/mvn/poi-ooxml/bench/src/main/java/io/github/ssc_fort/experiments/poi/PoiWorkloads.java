package io.github.ssc_fort.experiments.poi;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ddf.DefaultEscherRecordFactory;
import org.apache.poi.ddf.EscherRecord;
import org.apache.poi.ddf.EscherRecordFactory;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackagePart;
import org.apache.poi.openxml4j.opc.PackageRelationship;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFGroupShape;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The set of TTT-instance workloads for POI. Each entry pairs a depth-parameterised generator
 * {@code g(n)} with the POI trigger that exercises the corresponding recursive traversal, so the
 * bench can attempt input generation for every catalogued composite (results/findings.json).
 *
 * <p>SpreadsheetML/PresentationML inputs are built with POI's own write API, so they are
 * guaranteed valid; the trigger then re-reads/evaluates them and that is the cost we measure.
 */
public final class PoiWorkloads {

    private PoiWorkloads() {}

    public static List<Workload> all() {
        List<Workload> ws = new ArrayList<>();
        ws.add(formulaDependencyGraph());   // #1 many-to-many (WorkbookEvaluator)
        ws.add(nestedFormula());            // #2 expression tree (FormulaParser)
        ws.add(groupShapes());              // #3 Composite (GroupShape)
        ws.add(ole2CyclicChain());          // #4 OLE2/POIFS cyclic block chain (binary container)
        ws.add(escherNested());             // #5 nested Escher container records (binary drawing)
        ws.add(opcCyclicRelationships());   // #6 OPC relationship-graph cycle
        ws.add(nestedTables());             // baseline recursion (tree)
        ws.add(flatTables());               // linear control
        return ws;
    }

    // ---- #1 formula dependency graph: A(k) = A(k+1)+A(k+1); evaluate all ----
    private static Workload formulaDependencyGraph() {
        return new Workload() {
            public String name() { return "formula-graph"; }
            public String targets() { return "Cell reference graph (WorkbookEvaluator.evaluate)"; }
            public String instanceDir() { return "01-formula-dependency-graph"; }
            public String inputExtension() { return "xlsx"; }
            public byte[] generate(int depth) throws Exception {
                int n = depth + 1;                       // rows A1..An
                try (XSSFWorkbook wb = new XSSFWorkbook()) {
                    Sheet sh = wb.createSheet("S");
                    for (int er = 1; er <= n; er++) {
                        Row row = sh.createRow(er - 1);
                        Cell c = row.createCell(0);
                        if (er == n) c.setCellValue(1.0);
                        else c.setCellFormula("A" + (er + 1) + "+A" + (er + 1));
                    }
                    return toBytes(wb);
                }
            }
            public void trigger(byte[] input) throws Exception {
                try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(input))) {
                    FormulaEvaluator ev = wb.getCreationHelper().createFormulaEvaluator();
                    ev.evaluateAll();                    // forces the recursive dependency walk
                }
            }
        };
    }

    // ---- #2 deeply nested formula: SUM(SUM(...1...)) n deep ----
    private static Workload nestedFormula() {
        return new Workload() {
            public String name() { return "nested-formula"; }
            public String targets() { return "Ptg expression tree (FormulaParser.parse)"; }
            public String instanceDir() { return "02-nested-formula"; }
            public String inputExtension() { return "xlsx"; }
            public byte[] generate(int depth) throws Exception {
                StringBuilder f = new StringBuilder();
                for (int i = 0; i < depth; i++) f.append("SUM(");
                f.append("1");
                for (int i = 0; i < depth; i++) f.append(")");
                try (XSSFWorkbook wb = new XSSFWorkbook()) {
                    Sheet sh = wb.createSheet("S");
                    sh.createRow(0).createCell(0).setCellFormula(f.toString());
                    return toBytes(wb);
                }
            }
            public void trigger(byte[] input) throws Exception {
                try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(input))) {
                    FormulaEvaluator ev = wb.getCreationHelper().createFormulaEvaluator();
                    ev.evaluate(wb.getSheetAt(0).getRow(0).getCell(0));   // recursive parse+eval
                }
            }
        };
    }

    // ---- #3 nested DrawingML group shapes (Composite: GroupShape is Shape + ShapeContainer) ----
    private static Workload groupShapes() {
        return new Workload() {
            public String name() { return "group-shapes"; }
            public String targets() { return "GroupShape composite (ShapeContainer.getShapes)"; }
            public String instanceDir() { return "03-group-shape-tree"; }
            public String inputExtension() { return "pptx"; }
            public byte[] generate(int depth) {
                // raw-OOXML generator (pure JDK, validated with python-pptx) — no POI needed to build
                return PptxGenerators.nestedGroupsPptx(depth);
            }
            public void trigger(byte[] input) throws Exception {
                try (XMLSlideShow ppt = new XMLSlideShow(new ByteArrayInputStream(input))) {
                    for (XSLFSlide s : ppt.getSlides()) walk(s.getShapes());
                }
            }
            private void walk(List<XSLFShape> shapes) {
                for (XSLFShape s : shapes) {
                    if (s instanceof XSLFGroupShape) walk(((XSLFGroupShape) s).getShapes());
                }
            }
        };
    }

    // ---- #4 crafted OLE2 with a cyclic directory-sector chain (binary container) ----
    private static Workload ole2CyclicChain() {
        return new Workload() {
            public String name() { return "ole2-cycle"; }
            public String targets() { return "POIFS block chain (POIFSFileSystem directory read)"; }
            public String instanceDir() { return "04-ole2-poifs-block-chains"; }
            public String inputExtension() { return "xls"; }
            public byte[] generate(int depth) {
                // "depth" = cycle length; the malformed chain 1..depth->1 (raw binary, no POI)
                return Ole2Generators.cyclicDirectoryChain(Math.max(1, depth));
            }
            public void trigger(byte[] input) throws Exception {
                // opening reads the directory chain -> follows the cycle (loops) or is rejected
                try (POIFSFileSystem fs = new POIFSFileSystem(new ByteArrayInputStream(input))) {
                    fs.getRoot().getEntryNames();
                }
            }
        };
    }

    // ---- #5 nested Escher container records (binary DrawingML) ----
    private static Workload escherNested() {
        return new Workload() {
            public String name() { return "escher-nested"; }
            public String targets() { return "Escher record tree (EscherContainerRecord.fillFields)"; }
            public String instanceDir() { return "05-escher-record-tree"; }
            public String inputExtension() { return "dat"; }
            public byte[] generate(int depth) {
                return EscherGenerators.nestedContainers(Math.max(1, depth));
            }
            public void trigger(byte[] input) {
                EscherRecordFactory f = new DefaultEscherRecordFactory();
                EscherRecord r = f.createRecord(input, 0);
                r.fillFields(input, 0, f);      // recursive parse of the nested containers
            }
        };
    }

    // ---- #6 cyclic OPC relationship graph ----
    private static final String NEXT_REL = "http://example.com/ttt/next";

    private static Workload opcCyclicRelationships() {
        return new Workload() {
            public String name() { return "opc-cycle"; }
            public String targets() { return "OPC relationship graph (getRelatedPart walk)"; }
            public String instanceDir() { return "06-opc-relationship-graph"; }
            public String inputExtension() { return "xlsx"; }
            public byte[] generate(int depth) {
                return OpcGenerators.cyclicRelationshipsXlsx(Math.max(1, depth));
            }
            public void trigger(byte[] input) throws Exception {
                // OPCPackage.open itself is fine; the hazard is a client that walks related parts
                // without a visited set. This follows the cyclic "next" relationships -> loops.
                try (OPCPackage pkg = OPCPackage.open(new ByteArrayInputStream(input))) {
                    for (PackagePart part : pkg.getParts()) {
                        for (PackageRelationship rel : part.getRelationships()) {
                            if (NEXT_REL.equals(rel.getRelationshipType())) { walk(part, rel); return; }
                        }
                    }
                }
            }
            private void walk(PackagePart from, PackageRelationship rel) throws Exception {
                PackagePart next = from.getRelatedPart(rel);
                if (next == null) return;
                for (PackageRelationship r : next.getRelationships()) {
                    if (NEXT_REL.equals(r.getRelationshipType())) walk(next, r);   // cycle -> unbounded
                }
            }
        };
    }

    // ---- baseline recursion (tree) and linear control, via the raw-OOXML generators ----
    private static Workload nestedTables() {
        return new Workload() {
            public String name() { return "nested-tables"; }
            public String targets() { return "XWPFTable nested (tree — control/baseline)"; }
            public String instanceDir() { return "_controls"; }
            public String inputExtension() { return "docx"; }
            public byte[] generate(int depth) { return PoiGenerators.nestedTablesDocx(depth); }
            public void trigger(byte[] input) throws Exception { parseDocx(input); }
        };
    }

    private static Workload flatTables() {
        return new Workload() {
            public String name() { return "flat-tables"; }
            public String targets() { return "linear control (sibling tables)"; }
            public String instanceDir() { return "_controls"; }
            public String inputExtension() { return "docx"; }
            public byte[] generate(int depth) { return PoiGenerators.flatTablesDocx(depth); }
            public void trigger(byte[] input) throws Exception { parseDocx(input); }
        };
    }

    private static void parseDocx(byte[] input) throws Exception {
        try (XWPFDocument d = new XWPFDocument(new ByteArrayInputStream(input))) {
            d.getTables();
        }
    }

    private static byte[] toBytes(Workbook wb) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        return bos.toByteArray();
    }
}
