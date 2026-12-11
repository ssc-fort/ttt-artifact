//! TRIGGER: which recursive cycles can the crate's public API reach?
//!
//! Entry points are public functions and methods, plus methods of trait impls
//! (`impl FromStr for Yaml` can be called wherever the trait is used). We prefer
//! entries that take input-like arguments (`&str`, `&[u8]`, `String`, a generic
//! `R: Read`, a `dyn` object) and record the call path from the entry to the cycle.

use rustc_hir::def::DefKind;
use rustc_hir::def_id::{DefId, LocalDefId};
use rustc_middle::ty::{self, TyCtxt};

use crate::callgraph::CallGraph;
use crate::traversal::Recursion;

pub struct Trigger {
    /// Call-graph nodes from the public entry (first) to a function on the cycle (last).
    pub path: Vec<usize>,
    pub takes_input: bool,
}

/// For each recursion: how the public API reaches it, if it does.
pub fn find(tcx: TyCtxt<'_>, calls: &CallGraph, recursions: &[Recursion]) -> Vec<Option<Trigger>> {
    let public: Vec<usize> = (0..calls.fns.len()).filter(|&f| is_public(tcx, calls.fns[f])).collect();
    let (with_input, others): (Vec<usize>, Vec<usize>) =
        public.into_iter().partition(|&f| takes_input(tcx, calls.fns[f]));
    let from_input = bfs(&calls.succ, &with_input);
    let from_others = bfs(&calls.succ, &others);

    recursions
        .iter()
        .map(|r| {
            let via = |parent: &[Option<usize>], takes_input| {
                r.fns.iter().find_map(|&f| path(parent, f)).map(|path| Trigger { path, takes_input })
            };
            via(&from_input, true).or_else(|| via(&from_others, false))
        })
        .collect()
}

/// Public functions whose return type contains `composite`: they hand a (possibly deep)
/// value to the caller, who frees it later (Kind C, drop recursion).
pub fn returning(tcx: TyCtxt<'_>, calls: &CallGraph, composite: DefId) -> Vec<usize> {
    (0..calls.fns.len())
        .filter(|&f| is_public(tcx, calls.fns[f]))
        .filter(|&f| {
            let output = tcx.fn_sig(calls.fns[f]).instantiate_identity().skip_binder().output();
            output.walk().any(|a| {
                a.as_type()
                    .is_some_and(|t| matches!(t.kind(), ty::Adt(adt, _) if adt.did() == composite))
            })
        })
        .collect()
}

fn is_public(tcx: TyCtxt<'_>, f: LocalDefId) -> bool {
    if !matches!(tcx.def_kind(f), DefKind::Fn | DefKind::AssocFn) {
        return false;
    }
    if tcx.effective_visibilities(()).is_reachable(f) {
        return true;
    }
    // methods in `impl SomeTrait for SomeType` are callable through the trait
    tcx.trait_impl_of_assoc(f.to_def_id()).is_some()
}

fn takes_input(tcx: TyCtxt<'_>, f: LocalDefId) -> bool {
    let sig = tcx.fn_sig(f).instantiate_identity().skip_binder();
    sig.inputs().iter().any(|input| {
        input.walk().any(|a| {
            a.as_type().is_some_and(|t| match t.kind() {
                ty::Str | ty::Param(_) | ty::Dynamic(..) => true,
                ty::Slice(elem) => *elem == tcx.types.u8,
                ty::Adt(adt, _) => tcx.def_path_str(adt.did()).ends_with("string::String"),
                _ => false,
            })
        })
    })
}

/// Breadth-first search from several start nodes.
/// `parent[n]` is the node we reached `n` from (a start node is its own parent).
fn bfs(succ: &[Vec<usize>], starts: &[usize]) -> Vec<Option<usize>> {
    let mut parent = vec![None; succ.len()];
    let mut queue = std::collections::VecDeque::new();
    for &s in starts {
        parent[s] = Some(s);
        queue.push_back(s);
    }
    while let Some(v) = queue.pop_front() {
        for &w in &succ[v] {
            if parent[w].is_none() {
                parent[w] = Some(v);
                queue.push_back(w);
            }
        }
    }
    parent
}

/// The path from a start node to `to`, following `parent` links back.
fn path(parent: &[Option<usize>], to: usize) -> Option<Vec<usize>> {
    let mut path = vec![to];
    let mut node = to;
    loop {
        let p = parent[node]?;
        if p == node {
            path.reverse();
            return Some(path);
        }
        path.push(p);
        node = p;
    }
}
