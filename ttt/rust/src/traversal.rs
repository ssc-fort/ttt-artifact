//! TRAVERSAL: recursive cycles in the call graph, classified by kind.
//!
//! Kind A, child-passing (the paper's traversal): a function in the cycle takes
//! a composite value and calls back into the cycle with a *part* of it: a field,
//! an element, something obtained by iterating it.
//!     emit_node(node: &Yaml) -> emit_array(v = the Vec inside node) -> emit_val(x = an element of v)
//!
//! Kind B, other recursion: the cycle recurses, but not on a part of a composite
//! parameter. Recursive-descent parsing is the usual case: the depth follows the
//! input's nesting (`load_node -> load_sequence -> load_node` on each `[`).
//!
//! (Kind C, recursion in compiler-generated drop code, comes from the topology:
//! see `Composite::custom_drop`.)

use rustc_data_structures::fx::FxHashSet;
use rustc_middle::mir::{Body, Local, Place, ProjectionElem, Rvalue, StatementKind, TerminatorKind};
use rustc_middle::ty::TyCtxt;

use crate::callgraph::{self, CallGraph};
use crate::scc;
use crate::topology::Topology;

pub enum Kind {
    ChildPassing,
    Other,
}

pub struct Recursion {
    /// The functions on the cycle (call-graph node indices).
    pub fns: Vec<usize>,
    pub kind: Kind,
    /// For Kind A: which call passes a part of the value.
    pub evidence: Option<String>,
}

pub fn find(tcx: TyCtxt<'_>, calls: &CallGraph, topology: &Topology) -> Vec<Recursion> {
    scc::tarjan(&calls.succ)
        .into_iter()
        .filter(|cycle| scc::is_cycle(cycle, &calls.succ))
        .map(|fns| {
            let evidence = fns.iter().find_map(|&f| passes_part(tcx, calls, topology, f, &fns));
            let kind = if evidence.is_some() { Kind::ChildPassing } else { Kind::Other };
            Recursion { fns, kind, evidence }
        })
        .collect()
}

/// Does function `f` call back into its cycle with a part of a composite parameter?
fn passes_part(tcx: TyCtxt<'_>, calls: &CallGraph, topology: &Topology, f: usize, cycle: &[usize]) -> Option<String> {
    let caller = calls.fns[f];
    let body = tcx.optimized_mir(caller);
    let parts = Parts::of(body, topology);

    for block in body.basic_blocks.iter() {
        let Some((func, args)) = block.terminator.as_ref().and_then(callgraph::call_of) else { continue };
        let callee = callgraph::resolve(tcx, caller, func)
            .into_iter()
            .filter_map(|d| d.as_local().and_then(|l| calls.index.get(&l).copied()))
            .find(|i| cycle.contains(i));
        let Some(callee) = callee else { continue };

        for arg in args {
            if let Some(place) = arg.place()
                && parts.is_part(&place)
                && topology.mentions_composite(arg.ty(body, tcx))
            {
                return Some(format!(
                    "{} passes a part of its argument to {}",
                    tcx.def_path_str(caller),
                    tcx.def_path_str(calls.fns[callee])
                ));
            }
        }
    }
    None
}

/// Which local variables of a function hold a *part* of a composite parameter.
///
/// MIR names variables `_0` (return value), `_1.._n` (parameters), then temporaries.
/// For `match *node { Yaml::Array(ref v) => .. }` MIR contains `_5 = &(((*_2) as Array).0)`:
/// `_2` is the parameter `node`, and `as Array` / `.0` select a part of it, so `_5` is a part.
/// Parts spread through assignments and through calls (`v.iter()`, `iter.next()`).
struct Parts {
    params: FxHashSet<Local>,
    derived: FxHashSet<Local>,
}

impl Parts {
    fn of(body: &Body<'_>, topology: &Topology) -> Parts {
        let params = body.args_iter().filter(|&l| topology.mentions_composite(body.local_decls[l].ty)).collect();
        let mut parts = Parts { params, derived: FxHashSet::default() };

        // Repeat until nothing new is found (loops in the code can feed earlier statements).
        loop {
            let before = parts.derived.len();
            for block in body.basic_blocks.iter() {
                for stmt in &block.statements {
                    if let StatementKind::Assign(assign) = &stmt.kind {
                        let (dest, rvalue) = &**assign;
                        if places_read(rvalue).iter().any(|p| parts.is_part(p)) {
                            parts.derived.insert(dest.local);
                        }
                    }
                }
                if let Some(term) = &block.terminator
                    && let TerminatorKind::Call { args, destination, .. } = &term.kind
                {
                    // the result of a call on the value or a part of it: `v.iter()`, `it.next()`, `v.get(i)`
                    let on_value = args
                        .iter()
                        .filter_map(|a| a.node.place())
                        .any(|p| parts.is_part(&p) || parts.params.contains(&p.local));
                    if on_value {
                        parts.derived.insert(destination.local);
                    }
                }
            }
            if parts.derived.len() == before {
                return parts;
            }
        }
    }

    /// A place is a part if it is (inside) a derived local, or selects into a composite
    /// parameter (`node.0`, `node[i]`, `node as Array`; a bare `*node` is the same value).
    fn is_part(&self, place: &Place<'_>) -> bool {
        self.derived.contains(&place.local)
            || (self.params.contains(&place.local)
                && place.projection.iter().any(|e| !matches!(e, ProjectionElem::Deref)))
    }
}

/// The places an assignment's right-hand side reads from.
fn places_read<'tcx>(rvalue: &Rvalue<'tcx>) -> Vec<Place<'tcx>> {
    match rvalue {
        Rvalue::Use(op, _) | Rvalue::Cast(_, op, _) => op.place().into_iter().collect(),
        Rvalue::Ref(_, _, place) | Rvalue::RawPtr(_, place) | Rvalue::CopyForDeref(place) => vec![*place],
        Rvalue::Aggregate(_, ops) => ops.iter().filter_map(|op| op.place()).collect(),
        _ => Vec::new(),
    }
}
