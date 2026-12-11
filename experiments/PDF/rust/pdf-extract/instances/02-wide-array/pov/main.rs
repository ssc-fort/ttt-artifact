//! Sweep driver for the `pdf-extract` crate (PDF): depth + width shapes.
//!
//! Canonical PDF shape menu:
//!   nested-array  catalog /Dests -> obj 3 `[[[ ... ]]]` nested n deep (depth).
//!   wide-array    catalog /Dests -> obj 3 `[0 0 ... 0]` with n elements
//!                 (width, benign-intended: flat, not deep).
//!
//! pdf-extract loads the document via lopdf (which parses every xref object),
//! so the array in obj 3 is parsed during `extract_text_from_mem`. The
//! byte-building helper `assemble` and the `load` entry point are reused
//! verbatim from drivers/pdf-extract.

use harness_rt::{run, Case, Load};

/// Assemble a byte-exact PDF with a classic cross-reference table. `objects`
/// are numbered 1..=objects.len(); obj 1 must be the /Root.
fn assemble(objects: &[String]) -> Vec<u8> {
    let mut pdf = b"%PDF-1.7\n".to_vec();
    let mut offsets = Vec::with_capacity(objects.len());
    for (i, body) in objects.iter().enumerate() {
        let number = i + 1;
        offsets.push(pdf.len());
        pdf.extend_from_slice(format!("{number} 0 obj\n{body}\nendobj\n").as_bytes());
    }
    let size = objects.len() + 1;
    let xref_offset = pdf.len();
    pdf.extend_from_slice(b"xref\n");
    pdf.extend_from_slice(format!("0 {size}\n").as_bytes());
    pdf.extend_from_slice(b"0000000000 65535 f \n");
    for off in &offsets {
        pdf.extend_from_slice(format!("{off:010} 00000 n \n").as_bytes());
    }
    pdf.extend_from_slice(
        format!("trailer\n<< /Size {size} /Root 1 0 R >>\nstartxref\n{xref_offset}\n%%EOF\n")
            .as_bytes(),
    );
    pdf
}

/// Catalog /Dests -> obj 3 holding `body`; empty pages tree so text extraction
/// finishes cleanly after parsing.
fn with_object(body: String) -> Vec<u8> {
    let objects = vec![
        "<< /Type /Catalog /Pages 2 0 R /Dests 3 0 R >>".to_string(),
        "<< /Type /Pages /Kids [] /Count 0 >>".to_string(),
        body,
    ];
    assemble(&objects)
}

/// depth: obj 3 is `[[[ ... ]]]` nested n deep.
fn nested_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut inner = String::with_capacity(2 * n + 1);
    for _ in 0..n {
        inner.push('[');
    }
    inner.push('0');
    for _ in 0..n {
        inner.push(']');
    }
    with_object(inner)
}

/// width: obj 3 is a flat array of n elements `[0 0 ... 0]` (benign-intended).
fn wide_array(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut inner = String::with_capacity(2 * n + 2);
    inner.push('[');
    for i in 0..n {
        if i > 0 {
            inner.push(' ');
        }
        inner.push('0');
    }
    inner.push(']');
    with_object(inner)
}

fn load(bytes: &[u8]) -> Load {
    match pdf_extract::extract_text_from_mem(bytes) {
        Ok(_text) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "wide-array", gen: wide_array, load },
    ]);
}
