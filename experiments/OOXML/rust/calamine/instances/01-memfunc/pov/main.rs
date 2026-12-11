//! Sweep driver for the `calamine` crate (OOXML / .xlsb): depth + width shapes.
//!
//! Canonical office shape menu:
//!   memfunc    one BrtFmlaNum cell whose rgce is n nested PtgMemFunc tokens, so
//!              xlsb::parse_formula recurses once per token (depth, existing).
//!   flat-cells one worksheet whose sheetData holds n BrtFmlaNum cells, each a
//!              trivial `PtgInt 0` formula, in row 0 columns 0..n (width,
//!              benign-intended: many cells, no nesting).
//!
//! The BIFF12 record encoder (`record`, `utf16le`, `workbook_bin`,
//! `WORKBOOK_RELS`) and the `load` entry point are reused verbatim from
//! drivers/calamine. The width payload reuses the same proven single-cell
//! layout (col u32 + 14-byte header + cce u32 + rgce), emitted n times, so it
//! is a valid .xlsb built with the same helpers.

use std::io::{Cursor, Write};

use calamine::Reader;
use harness_rt::{run, Case, Load};
use zip::write::SimpleFileOptions;

/// Encode one BIFF12 record: type varint, length varint, payload.
fn record(id: u16, payload: &[u8]) -> Vec<u8> {
    let mut v = Vec::with_capacity(payload.len() + 6);
    // record type: 7-bit varint, up to 2 bytes
    if id < 0x80 {
        v.push(id as u8);
    } else {
        v.push((id & 0x7F) as u8 | 0x80);
        v.push(((id >> 7) & 0x7F) as u8);
    }
    // length: 7-bit varint, up to 4 bytes
    let mut len = payload.len();
    for _ in 0..4 {
        let mut b = (len & 0x7F) as u8;
        len >>= 7;
        if len > 0 {
            b |= 0x80;
            v.push(b);
        } else {
            v.push(b);
            break;
        }
    }
    v.extend_from_slice(payload);
    v
}

/// UTF-16LE bytes of an ASCII string.
fn utf16le(s: &str) -> Vec<u8> {
    s.encode_utf16().flat_map(|u| u.to_le_bytes()).collect()
}

/// xl/workbook.bin: one BrtBundleSh (Sheet1 -> rId1), BrtEndBundleShs, then a
/// post-names record so read_workbook returns.
fn workbook_bin() -> Vec<u8> {
    let mut sh = Vec::new();
    sh.extend_from_slice(&0u32.to_le_bytes()); // hsState = visible
    sh.extend_from_slice(&0u32.to_le_bytes()); // iTabID
    let relid = "rId1";
    sh.extend_from_slice(&(relid.chars().count() as u32).to_le_bytes()); // relid cch
    sh.extend_from_slice(&utf16le(relid));
    let name = "Sheet1";
    sh.extend_from_slice(&(name.chars().count() as u32).to_le_bytes()); // name cch
    sh.extend_from_slice(&utf16le(name));

    let mut out = Vec::new();
    out.extend_from_slice(&record(0x009C, &sh)); // BrtBundleSh
    out.extend_from_slice(&record(0x0090, &[])); // BrtEndBundleShs
    out.extend_from_slice(&record(0x0084, &[])); // a post-BrtName record -> return Ok
    out
}

const WORKBOOK_RELS: &str = r#"<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.bin"/>
</Relationships>"#;

/// Nested PtgMemFunc rgce: n wrappers `[0x29][cce u16][inner]` around a terminal
/// PtgInt (0x1E, value 0). Depth is clamped so every `cce` fits in a u16.
fn nested_rgce(depth: usize) -> Vec<u8> {
    let mut inner: Vec<u8> = vec![0x1E, 0x00, 0x00]; // PtgInt 0
    for _ in 0..depth {
        let cce = inner.len();
        if cce > u16::MAX as usize {
            break; // cannot represent a deeper sub-expression length in a u16
        }
        let mut next = Vec::with_capacity(cce + 3);
        next.push(0x29); // PtgMemFunc
        next.extend_from_slice(&(cce as u16).to_le_bytes());
        next.extend_from_slice(&inner);
        inner = next;
    }
    inner
}

/// One BrtFmlaNum payload for a cell at column `col` with formula `rgce`:
/// 18-byte cell+num+grbit header, cce (u32), rgce.
fn fmla_cell(col: u32, rgce: &[u8]) -> Vec<u8> {
    let mut fmla = Vec::with_capacity(22 + rgce.len());
    fmla.extend_from_slice(&col.to_le_bytes()); // col
    fmla.extend_from_slice(&[0u8; 14]); // style(3)+pad+num(8)+grbit(2)
    fmla.extend_from_slice(&(rgce.len() as u32).to_le_bytes()); // cce
    fmla.extend_from_slice(rgce);
    fmla
}

/// depth: sheet with one deeply nested PtgMemFunc formula cell.
fn sheet_bin_nested(depth: usize) -> Vec<u8> {
    let rgce = nested_rgce(depth);
    let mut out = Vec::new();
    out.extend_from_slice(&record(0x0094, &[0u8; 16])); // BrtWsDim (16-byte dims)
    out.extend_from_slice(&record(0x0091, &[])); // BrtBeginSheetData
    out.extend_from_slice(&record(0x0009, &fmla_cell(0, &rgce))); // BrtFmlaNum
    out.extend_from_slice(&record(0x0092, &[])); // BrtEndSheetData
    out
}

/// width: sheet with n trivial `PtgInt 0` formula cells in row 0, cols 0..n.
fn sheet_bin_wide(n: usize) -> Vec<u8> {
    let rgce = nested_rgce(0); // just PtgInt 0
    let mut out = Vec::new();
    out.extend_from_slice(&record(0x0094, &[0u8; 16])); // BrtWsDim
    out.extend_from_slice(&record(0x0091, &[])); // BrtBeginSheetData
    for col in 0..n as u32 {
        out.extend_from_slice(&record(0x0009, &fmla_cell(col, &rgce))); // BrtFmlaNum
    }
    out.extend_from_slice(&record(0x0092, &[])); // BrtEndSheetData
    out
}

/// Pack the given sheet bytes into a minimal, valid .xlsb zip.
fn pack(sheet: &[u8]) -> Vec<u8> {
    let mut zip = zip::ZipWriter::new(Cursor::new(Vec::new()));
    let opts = SimpleFileOptions::default().compression_method(zip::CompressionMethod::Stored);
    let mut put = |name: &str, data: &[u8]| {
        zip.start_file(name, opts).unwrap();
        zip.write_all(data).unwrap();
    };
    put("xl/workbook.bin", &workbook_bin());
    put("xl/_rels/workbook.bin.rels", WORKBOOK_RELS.as_bytes());
    put("xl/worksheets/sheet1.bin", sheet);
    zip.finish().unwrap().into_inner()
}

fn memfunc(n: u64) -> Vec<u8> {
    let depth = (n as usize).min(21_845); // u16 cce caps single-record nesting
    pack(&sheet_bin_nested(depth))
}

fn flat_cells(n: u64) -> Vec<u8> {
    pack(&sheet_bin_wide(n as usize))
}

fn load(bytes: &[u8]) -> Load {
    let cursor = Cursor::new(bytes.to_vec());
    let mut xlsb: calamine::Xlsb<_> = match calamine::Xlsb::new(cursor) {
        Ok(x) => x,
        Err(e) => return Load::Domain(format!("open: {e:?}")),
    };
    match xlsb.worksheet_formula("Sheet1") {
        Ok(_range) => Load::Parsed,
        Err(e) => Load::Domain(format!("{e:?}")),
    }
}

fn main() {
    run(&[
        Case { name: "memfunc", gen: memfunc, load },
        Case { name: "flat-cells", gen: flat_cells, load },
    ]);
}
