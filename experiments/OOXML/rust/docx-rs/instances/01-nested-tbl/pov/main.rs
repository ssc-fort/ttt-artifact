//! Sweep driver for the `docx-rs` crate (OOXML / .docx): depth + width shapes.
//!
//! Canonical office shape menu:
//!   nested-tbl   n nested `<w:tbl><w:tr><w:tc>…` tables (depth, existing).
//!   nested-sdt   n nested `<w:sdt><w:sdtContent>…` tags (depth, existing).
//!   wide-rows    one flat `<w:tbl>` with n sibling `<w:tr><w:tc></w:tc></w:tr>`
//!                rows (width, benign-intended: flat, not deep).
//!
//! The .docx/zip builder (`docx`, `document_wrap`) and the `load` entry point
//! are reused verbatim from drivers/docx-rs, so the width payload is a valid
//! package built with the same helper.

use std::io::{Cursor, Write};

use harness_rt::{run, Case, Load};
use zip::write::SimpleFileOptions;

const CONTENT_TYPES: &str = r#"<?xml version="1.0" encoding="UTF-8"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"#;

const PACKAGE_RELS: &str = r#"<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"#;

const DOC_RELS: &str = r#"<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
</Relationships>"#;

/// Wrap a document.xml body in a minimal, valid .docx (zip) package.
fn docx(document_xml: &str) -> Vec<u8> {
    let mut zip = zip::ZipWriter::new(Cursor::new(Vec::new()));
    let opts = SimpleFileOptions::default().compression_method(zip::CompressionMethod::Stored);
    let mut put = |name: &str, data: &str| {
        zip.start_file(name, opts).unwrap();
        zip.write_all(data.as_bytes()).unwrap();
    };
    put("[Content_Types].xml", CONTENT_TYPES);
    put("_rels/.rels", PACKAGE_RELS);
    put("word/_rels/document.xml.rels", DOC_RELS);
    put("word/document.xml", document_xml);
    zip.finish().unwrap().into_inner()
}

fn document_wrap(body_inner: &str) -> String {
    format!(
        "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\
         <w:body>{body_inner}</w:body></w:document>"
    )
}

/// depth: n nested tables: `<w:tbl><w:tr><w:tc> ... </w:tc></w:tr></w:tbl>`.
fn nested_tbl(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(24 * n);
    for _ in 0..n {
        s.push_str("<w:tbl><w:tr><w:tc>");
    }
    for _ in 0..n {
        s.push_str("</w:tc></w:tr></w:tbl>");
    }
    docx(&document_wrap(&s))
}

/// depth: n nested structured-data tags: `<w:sdt><w:sdtContent> ...`.
fn nested_sdt(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(24 * n);
    for _ in 0..n {
        s.push_str("<w:sdt><w:sdtContent>");
    }
    for _ in 0..n {
        s.push_str("</w:sdtContent></w:sdt>");
    }
    docx(&document_wrap(&s))
}

/// width: one flat table with n sibling rows, each one empty cell
/// (benign-intended: no nesting, just many rows).
fn wide_rows(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::with_capacity(24 * n + 16);
    s.push_str("<w:tbl>");
    for _ in 0..n {
        s.push_str("<w:tr><w:tc></w:tc></w:tr>");
    }
    s.push_str("</w:tbl>");
    docx(&document_wrap(&s))
}

fn load(bytes: &[u8]) -> Load {
    match docx_rs::read_docx(bytes) {
        Ok(_doc) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-tbl", gen: nested_tbl, load },
        Case { name: "nested-sdt", gen: nested_sdt, load },
        Case { name: "wide-rows", gen: wide_rows, load },
    ]);
}
