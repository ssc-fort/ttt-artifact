//! CONDITIONS: where a recursive cycle could stop, as source excerpts for an LLM to judge.
//!
//! For every function on a cycle we record
//!   - its source location (file:first-last line), so the whole function can be read,
//!   - the recursive calls: the lines that re-enter the cycle,
//!   - the conditions that may bound the recursion: ordering comparisons
//!     (`depth > max`, `self.level >= LIMIT`) and checked arithmetic
//!     (`self.flow_level.checked_add(1)`).
//! Depth checks often live in a helper (`self.enter_nested()?`), so we also collect the
//! conditions of the functions the cycle calls directly.
//!
//! We do not decide whether a condition really limits the nesting; that is the LLM's job.
//! Each excerpt looks like `src/scanner.rs:1456  self.flow_level.checked_add(1)`.

use rustc_data_structures::fx::FxHashSet;
use rustc_hir::def_id::LocalDefId;
use rustc_middle::mir::{BinOp, Rvalue, StatementKind};
use rustc_middle::ty::{self, TyCtxt};
use rustc_span::Span;

use crate::callgraph::{self, CallGraph};
use crate::traversal::Recursion;

pub struct Site {
    pub function: usize,
    /// "src/parser.rs:417-441"
    pub source: String,
    pub recursive_calls: Vec<String>,
    pub conditions: Vec<String>,
}

pub struct Conditions {
    pub sites: Vec<Site>,
    /// conditions in functions the cycle calls directly: "callee  src/x.rs:12  depth > MAX"
    pub in_callees: Vec<String>,
}

pub fn find(tcx: TyCtxt<'_>, calls: &CallGraph, recursion: &Recursion) -> Conditions {
    let cycle = &recursion.fns;
    let mut sites = Vec::new();
    let mut in_callees = Vec::new();
    let mut seen_callees = FxHashSet::default();

    for &f in cycle {
        let def = calls.fns[f];
        sites.push(Site {
            function: f,
            source: function_source(tcx, def),
            recursive_calls: recursive_calls(tcx, calls, def, cycle),
            conditions: conditions_in(tcx, def),
        });
        for &g in &calls.succ[f] {
            if !cycle.contains(&g) && seen_callees.insert(g) {
                let name = tcx.def_path_str(calls.fns[g]);
                in_callees.extend(conditions_in(tcx, calls.fns[g]).into_iter().map(|c| format!("{name}  {c}")));
            }
        }
    }
    Conditions { sites, in_callees }
}

/// The calls in `def` that go back into the cycle.
fn recursive_calls(tcx: TyCtxt<'_>, calls: &CallGraph, def: LocalDefId, cycle: &[usize]) -> Vec<String> {
    let body = tcx.optimized_mir(def);
    let mut out = Vec::new();
    for block in body.basic_blocks.iter() {
        let Some(term) = &block.terminator else { continue };
        let Some((func, _)) = callgraph::call_of(term) else { continue };
        let into_cycle = callgraph::resolve(tcx, def, func)
            .iter()
            .filter_map(|d| d.as_local().and_then(|l| calls.index.get(&l)))
            .any(|i| cycle.contains(i));
        if into_cycle {
            out.push(excerpt(tcx, term.source_info.span));
        }
    }
    dedup(out)
}

/// Ordering comparisons and `checked_*` arithmetic in `def`.
fn conditions_in(tcx: TyCtxt<'_>, def: LocalDefId) -> Vec<String> {
    let body = tcx.optimized_mir(def);
    let mut out = Vec::new();
    for block in body.basic_blocks.iter() {
        for stmt in &block.statements {
            if let StatementKind::Assign(assign) = &stmt.kind
                && let Rvalue::BinaryOp(BinOp::Lt | BinOp::Le | BinOp::Gt | BinOp::Ge, _) = &assign.1
            {
                let text = excerpt(tcx, stmt.source_info.span);
                // the compiler adds `index < len` checks for every `a[i]`; those have no `<`/`>` in the source
                if text.contains('<') || text.contains('>') {
                    out.push(text);
                }
            }
        }
        if let Some(term) = &block.terminator
            && let Some((func, _)) = callgraph::call_of(term)
            && let Some(constant) = func.constant()
            && let ty::FnDef(callee, _) = *constant.const_.ty().kind()
            && tcx.item_name(callee).as_str().starts_with("checked_")
        {
            out.push(excerpt(tcx, term.source_info.span));
        }
    }
    dedup(out)
}

/// "src/parser.rs:417-441" for the whole function, body included.
fn function_source(tcx: TyCtxt<'_>, def: LocalDefId) -> String {
    let span = tcx.hir_span_with_body(tcx.local_def_id_to_hir_id(def));
    let sm = tcx.sess.source_map();
    let (start, end) = (sm.lookup_char_pos(span.lo()), sm.lookup_char_pos(span.hi()));
    format!("{}:{}-{}", sm.filename_for_diagnostics(&start.file.name), start.line, end.line)
}

/// "src/scanner.rs:1456  self.flow_level.checked_add(1)", whitespace collapsed, at most 120 chars.
fn excerpt(tcx: TyCtxt<'_>, span: Span) -> String {
    let span = span.source_callsite(); // code from a macro: point at the macro call
    let sm = tcx.sess.source_map();
    let loc = sm.lookup_char_pos(span.lo());
    let code = sm.span_to_snippet(span).unwrap_or_default();
    let mut code = code.split_whitespace().collect::<Vec<_>>().join(" ");
    if code.chars().count() > 120 {
        code = code.chars().take(117).collect::<String>() + "...";
    }
    format!("{}:{}  {}", sm.filename_for_diagnostics(&loc.file.name), loc.line, code)
}

fn dedup(mut v: Vec<String>) -> Vec<String> {
    let mut seen = FxHashSet::default();
    v.retain(|s| seen.insert(s.clone()));
    v
}
