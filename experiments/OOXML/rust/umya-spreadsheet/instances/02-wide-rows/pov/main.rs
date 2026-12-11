//! Sweep driver for the `umya-spreadsheet` crate (OOXML / .xlsx): depth/cycle
//! + width shapes.
//!
//! Canonical office shape menu:
//!   relloop    worksheet .rels whose Target points back at the worksheet, so
//!              read_rawrelationships recurses forever (existing cycle case).
//!   wide-rows  a worksheet whose sheetData holds n rows, each one cell (width,
//!              benign-intended: flat, not deep).
//!
//! The xlsx/zip builder (the constant package parts + the `put` closure) and
//! the `load` entry point are reused verbatim from drivers/umya-spreadsheet, so
//! the width payload is a valid package built with the same helper. The width
//! sheet simply replaces the empty `<sheetData/>` with n populated rows and
//! omits the self-referencing worksheet .rels.

use std::io::Write;

use harness_rt::{run, Case, Load};
use zip::write::SimpleFileOptions;

const CONTENT_TYPES: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"#;

const PACKAGE_RELS: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"#;

const WORKBOOK: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Sheet1" sheetId="1" r:id="rId1"/></sheets></workbook>"#;

const WORKBOOK_RELS: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
<Relationship Id="rId5" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"#;

const STYLES: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><fonts count="1"><font><sz val="11"/><color theme="1"/><name val="Calibri"/><family val="2"/><scheme val="minor"/></font></fonts><fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills><borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs><cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles><dxfs count="0"/></styleSheet>"#;

const SHEET1: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><dimension ref="A1"/><sheetData/></worksheet>"#;

/// The self-referencing worksheet relationships: Target="sheet1.xml" resolves
/// back to xl/worksheets/sheet1.xml, whose own .rels is this same file.
const SHEET1_RELS_SELFLOOP: &str = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="r1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink" Target="sheet1.xml"/>
</Relationships>"#;

/// A worksheet XML whose sheetData holds n rows, each with a single numeric
/// cell in column A. Flat (width), valid.
fn wide_sheet(n: usize) -> String {
    let last = n.max(1);
    let mut body = String::with_capacity(48 * n + 256);
    body.push_str(
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n\
         <worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" \
         xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">",
    );
    body.push_str(&format!("<dimension ref=\"A1:A{last}\"/><sheetData>"));
    for i in 0..n {
        let r = i + 1;
        body.push_str(&format!("<row r=\"{r}\"><c r=\"A{r}\"><v>{i}</v></c></row>"));
    }
    body.push_str("</sheetData></worksheet>");
    body
}

/// Shared package builder. `sheet1`/`sheet1_rels` are supplied per shape;
/// `sheet1_rels` of `None` omits the worksheet .rels entirely.
fn build(sheet1: &str, sheet1_rels: Option<&str>) -> Vec<u8> {
    let mut zip = zip::ZipWriter::new(std::io::Cursor::new(Vec::new()));
    let opts = SimpleFileOptions::default().compression_method(zip::CompressionMethod::Stored);
    let mut put = |name: &str, data: &str| {
        zip.start_file(name, opts).unwrap();
        zip.write_all(data.as_bytes()).unwrap();
    };
    put("[Content_Types].xml", CONTENT_TYPES);
    put("_rels/.rels", PACKAGE_RELS);
    put("xl/workbook.xml", WORKBOOK);
    put("xl/_rels/workbook.xml.rels", WORKBOOK_RELS);
    put("xl/styles.xml", STYLES);
    put("xl/worksheets/sheet1.xml", sheet1);
    if let Some(rels) = sheet1_rels {
        put("xl/worksheets/_rels/sheet1.xml.rels", rels);
    }
    zip.finish().unwrap().into_inner()
}

fn relloop(_n: u64) -> Vec<u8> {
    build(SHEET1, Some(SHEET1_RELS_SELFLOOP))
}

/// width: n rows of one cell each; no worksheet .rels (no cycle).
fn wide_rows(n: u64) -> Vec<u8> {
    build(&wide_sheet(n as usize), None)
}

fn load(bytes: &[u8]) -> Load {
    // read() takes a Path; write the payload to a temp file inside the sandbox.
    let path = std::env::temp_dir().join(format!("umya_driver_{}.xlsx", std::process::id()));
    if std::fs::write(&path, bytes).is_err() {
        return Load::Domain("could not write temp file".into());
    }
    let result = match umya_spreadsheet::reader::xlsx::read(&path) {
        Ok(_book) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    };
    let _ = std::fs::remove_file(&path);
    result
}

fn main() {
    run(&[
        Case { name: "relloop", gen: relloop, load },
        Case { name: "wide-rows", gen: wide_rows, load },
    ]);
}
