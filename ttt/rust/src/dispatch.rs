//! DISPATCH: possible targets of calls the compiler cannot resolve on its own.
//!
//! `implementations`: a trait call on a generic or `dyn` receiver may run any
//!   implementation of that method in this crate (the paper's class-hierarchy rule).
//! `callbacks`: code outside the crate (serde, std) that is handed one of the
//!   crate's types may call that type's trait methods back.

use rustc_hir::def::DefKind;
use rustc_hir::def_id::{DefId, LocalDefId};
use rustc_middle::ty::{self, Ty, TyCtxt, TypeVisitableExt};
use rustc_type_ir::CallerBoundsIterator;

/// Every implementation of a trait method in this crate, plus the trait's default body.
///
/// Two filters keep this from inventing cycles:
/// 1. When the receiver is a generic `T`, an implementation only counts if its associated
///    types match what the caller requires of `T`. In yaml-rust2, `self.rdr.next()` with
///    `T: Iterator<Item = char>` must not reach `impl Iterator for Scanner` (`Item = Token`).
/// 2. When the receiver is a generic `T`, implementations for generic wrappers
///    (`impl<V: Visitor> Visitor for Wrapper<V>`) are skipped. A wrapper forwards to what it
///    wraps; that only recurses if the wrapper is nested inside itself in the types, which
///    is fixed when the program is compiled, not chosen by the input.
pub fn implementations<'tcx>(
    tcx: TyCtxt<'tcx>,
    caller: LocalDefId,
    method: DefId,
    args: ty::GenericArgs<'tcx>,
) -> Vec<DefId> {
    let Some(trait_id) = tcx.trait_of_assoc(method) else { return vec![method] };
    let receiver = args.type_at(0);
    let generic_receiver = matches!(receiver.kind(), ty::Param(_));
    let required = required_assoc_types(tcx, caller, trait_id, receiver);

    let mut out: Vec<DefId> = tcx
        .all_impls(trait_id)
        .filter(|imp| imp.is_local())
        .filter(|&imp| !(generic_receiver && is_generic_wrapper(tcx, imp)))
        .filter(|&imp| {
            required.iter().all(|&(assoc, want)| {
                let Some(&item) = tcx.impl_item_implementor_ids(imp).get(&assoc) else { return true };
                let have = tcx.type_of(item).instantiate_identity().skip_normalization();
                // only reject on a definite mismatch between two concrete types
                have == want || have.has_param() || want.has_param()
            })
        })
        .filter_map(|imp| tcx.impl_item_implementor_ids(imp).get(&method).copied())
        .collect();
    if tcx.defaultness(method).has_value() {
        out.push(method);
    }
    out
}

/// Methods of this crate that code outside it may call back.
///
/// serde example: `seed.deserialize(&mut *self.de)` hands our `&mut Deserializer` to
/// serde's generic code under the bound `D: serde::Deserializer`. serde then calls
/// `deserialize_any` etc. on it, which is how deserialisation recurses into nested
/// values. So: for every type argument of the call that is one of our types, every
/// method of its impls of the traits the callee requires is a possible target.
pub fn callbacks<'tcx>(tcx: TyCtxt<'tcx>, callee: DefId, args: ty::GenericArgs<'tcx>) -> Vec<DefId> {
    let required_traits: Vec<DefId> = tcx
        .clauses_of(callee) // the callee's `where` bounds, including those of its trait/impl
        .instantiate_identity(tcx)
        .clauses
        .into_iter()
        .filter_map(|clause| clause.skip_normalization().as_trait_clause())
        .map(|t| t.def_id())
        .collect();

    let mut out = Vec::new();
    for arg_ty in args.types() {
        let Some(local) = local_adt(arg_ty) else { continue };
        for &trait_id in &required_traits {
            for imp in tcx.all_impls(trait_id).filter(|i| i.is_local()) {
                let self_ty = tcx.type_of(imp).instantiate_identity().skip_normalization();
                if local_adt(self_ty) == Some(local) {
                    out.extend(
                        tcx.associated_item_def_ids(imp)
                            .iter()
                            .filter(|&&item| tcx.def_kind(item) == DefKind::AssocFn),
                    );
                }
            }
        }
    }
    out
}

/// The crate-local struct/enum behind a type, looking through references: `&mut Deserializer` -> `Deserializer`.
fn local_adt(ty: Ty<'_>) -> Option<DefId> {
    match ty.peel_refs().kind() {
        ty::Adt(adt, _) if adt.did().is_local() => Some(adt.did()),
        _ => None,
    }
}

/// `impl<V> Trait for Wrapper<V>`: an impl for a type that has type parameters of its own.
fn is_generic_wrapper(tcx: TyCtxt<'_>, imp: DefId) -> bool {
    let self_ty = tcx.type_of(imp).instantiate_identity().skip_normalization();
    self_ty.walk().any(|a| a.as_type().is_some_and(|t| matches!(t.kind(), ty::Param(_))))
}

/// The associated types the caller requires of `receiver` for this trait,
/// e.g. `T: Iterator<Item = char>` gives [(Iterator::Item, char)].
fn required_assoc_types<'tcx>(
    tcx: TyCtxt<'tcx>,
    caller: LocalDefId,
    trait_id: DefId,
    receiver: Ty<'tcx>,
) -> Vec<(DefId, Ty<'tcx>)> {
    if !matches!(receiver.kind(), ty::Param(_)) {
        return Vec::new();
    }
    tcx.param_env(caller)
        .caller_bounds()
        .non_trait_clauses() // `Item = char` style bounds
        .iter()
        .filter_map(|clause| clause.as_projection_clause())
        .map(|p| p.skip_binder())
        .filter(|p| p.projection_term.self_ty() == receiver && p.trait_def_id(tcx) == trait_id)
        .filter_map(|p| Some((p.projection_term.expect_projection_def_id(), p.term.as_type()?)))
        .collect()
}
