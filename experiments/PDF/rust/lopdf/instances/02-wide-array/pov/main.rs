//! Sweep driver for the `lopdf` crate (PDF): depth + width shapes.
//!
//! Canonical PDF shape menu:
//!   nested-array  one direct object `[[[ ... 0 ... ]]]` nested n deep (depth).
//!   wide-array    one direct object `[0 0 ... 0]` with n elements (width,
//!                 benign-intended: flat, not deep).
//!
//! Byte-building helper `assemble` and the `load` entry point are reused
//! verbatim from drivers/lopdf.

use harness_rt::{run, Case, Load};

/// Assemble a byte-exact PDF with a classic cross-reference table so every
/// object is read through the xref (not dropped by reconstruction). `objects`
/// are numbered 1..=objects.len() contiguously; obj 1 must be the /Root.
fn assemble(objects: &[String]) -> Vec<u8> {
    let mut pdf = b"%PDF-1.7\n".to_vec();
    let mut offsets = Vec::with_capacity(objects.len());
    for (i, body) in objects.iter().enumerate() {
        let number = i + 1;
        offsets.push(pdf.len());
        pdf.extend_from_slice(format!("{number} 0 obj\n{body}\nendobj\n").as_bytes());
    }
    let size = objects.len() + 1; // +1 for the free object 0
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

/// Wrap one direct-object body as obj 3, referenced from the catalog /Dests so
/// it is reached (and lopdf parses every xref object anyway).
fn with_object(body: String) -> Vec<u8> {
    let objects = vec![
        "<< /Type /Catalog /Pages 2 0 R /Dests 3 0 R >>".to_string(),
        "<< /Type /Pages /Kids [] /Count 0 >>".to_string(),
        body,
    ];
    assemble(&objects)
}

/// depth: one direct object with n nested arrays: `[[[ ... 0 ... ]]]`.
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

/// width: one flat PDF array of n elements: `[0 0 ... 0]` (benign-intended).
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
    match lopdf::Document::load_mem(bytes) {
        Ok(_doc) => Load::Parsed,
        Err(e) => Load::Domain(e.to_string()),
    }
}

fn main() {
    run(&[
        Case { name: "nested-array", gen: nested_array, load },
        Case { name: "wide-array", gen: wide_array, load },
    ]);
}
