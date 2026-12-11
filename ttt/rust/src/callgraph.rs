//! CALL GRAPH over the functions and closures of this crate.
//!
//! For each call in a function's MIR we ask the compiler which function it
//! runs. When it cannot tell (a trait call on a generic or `dyn` receiver), or
//! the call leaves the crate, dispatch.rs supplies the possible targets.
//!
//! A function that creates a closure gets an edge to the closure, so that
//! recursion through `iter().map(|x| self.walk(x))` is not lost.

use rustc_data_structures::fx::FxHashMap;
use rustc_hir::def::DefKind;
use rustc_hir::def_id::{DefId, LocalDefId};
use rustc_middle::mir::{AggregateKind, Operand, Rvalue, StatementKind, Terminator, TerminatorKind};
use rustc_middle::ty::{self, TyCtxt};

use crate::dispatch;

pub struct CallGraph {
    /// Node i is the function `fns[i]`.
    pub fns: Vec<LocalDefId>,
    pub index: FxHashMap<LocalDefId, usize>,
    /// `succ[i]`: the functions function i may call.
    pub succ: Vec<Vec<usize>>,
}

pub fn build(tcx: TyCtxt<'_>) -> CallGraph {
    let fns: Vec<LocalDefId> = tcx
        .hir_body_owners()
        .filter(|&d| matches!(tcx.def_kind(d), DefKind::Fn | DefKind::AssocFn | DefKind::Closure))
        .filter(|&d| tcx.is_mir_available(d))
        .collect();
    let index: FxHashMap<LocalDefId, usize> = fns.iter().enumerate().map(|(i, &f)| (f, i)).collect();

    let succ = fns
        .iter()
        .map(|&f| {
            let mut out: Vec<usize> = callees(tcx, f)
                .into_iter()
                .filter_map(|d| d.as_local().and_then(|l| index.get(&l).copied()))
                .collect();
            out.sort();
            out.dedup();
            out
        })
        .collect();
    CallGraph { fns, index, succ }
}

/// Every function `f` may call, plus the closures it creates.
fn callees(tcx: TyCtxt<'_>, f: LocalDefId) -> Vec<DefId> {
    let body = tcx.optimized_mir(f);
    let mut out = Vec::new();
    for block in body.basic_blocks.iter() {
        for stmt in &block.statements {
            if let StatementKind::Assign(assign) = &stmt.kind
                && let Rvalue::Aggregate(kind, _) = &assign.1
                && let AggregateKind::Closure(d, _)
                | AggregateKind::Coroutine(d, _)
                | AggregateKind::CoroutineClosure(d, _) = **kind
            {
                out.push(d);
            }
        }
        if let Some((func, _)) = block.terminator.as_ref().and_then(call_of) {
            out.extend(resolve(tcx, f, func));
        }
    }
    out
}

/// If this terminator is a call: the called operand and the arguments.
pub fn call_of<'a, 'tcx>(term: &'a Terminator<'tcx>) -> Option<(&'a Operand<'tcx>, Vec<&'a Operand<'tcx>>)> {
    match &term.kind {
        TerminatorKind::Call { func, args, .. } | TerminatorKind::TailCall { func, args, .. } => {
            Some((func, args.iter().map(|a| &a.node).collect()))
        }
        _ => None,
    }
}

/// Which function(s) a call of `func` inside `caller` can run.
pub fn resolve<'tcx>(tcx: TyCtxt<'tcx>, caller: LocalDefId, func: &Operand<'tcx>) -> Vec<DefId> {
    // Calls through function pointers have no constant callee; we don't follow them.
    let Some(constant) = func.constant() else { return Vec::new() };
    let ty::FnDef(def_id, args) = *constant.const_.ty().kind() else { return Vec::new() };

    let env = ty::TypingEnv::post_analysis(tcx, caller);
    let args = tcx.instantiate_bound_regions_with_erased(args);
    let mut targets = match ty::Instance::try_resolve(tcx, env, def_id, args) {
        Ok(Some(instance)) if !matches!(instance.def, ty::InstanceKind::Virtual(..)) => {
            vec![instance.def_id()]
        }
        // a trait method on a generic or `dyn` receiver
        _ => dispatch::implementations(tcx, caller, def_id, args),
    };
    // code outside this crate may call back into the crate's types it was handed
    if !targets.iter().all(|t| t.is_local()) {
        targets.extend(dispatch::callbacks(tcx, def_id, args));
    }
    targets
}
