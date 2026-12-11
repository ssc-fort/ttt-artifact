//! TOPOLOGY: which types of this crate can contain themselves?
//!
//! We draw an edge A -> B whenever a field of type A mentions type B, also
//! inside other types: `Vec<B>`, `Box<B>`, `HashMap<K, B>`, `Option<&B>`, ...
//! A `dyn Trait` field points to every type implementing `Trait` (the paper's
//! "subtype" rule). Types that lie on a cycle of this graph are *composite*:
//! input can nest them arbitrarily deep.
//!
//! Example (yaml-rust2): `enum Yaml { Array(Vec<Yaml>), Hash(LinkedHashMap<Yaml, Yaml>), .. }`
//! gives the edges Yaml -> Yaml, so Yaml is composite.

use rustc_data_structures::fx::{FxHashMap, FxHashSet};
use rustc_hir::def::DefKind;
use rustc_hir::def_id::DefId;
use rustc_middle::ty::{self, Ty, TyCtxt};

use crate::scc;

pub struct Composite {
    pub def_id: DefId,
    /// The fields through which this type reaches a type on its cycle: (field, target type).
    pub edges: Vec<(String, DefId)>,
    /// Has a hand-written `impl Drop`. Without one, freeing a deep value recurses (Kind C).
    pub custom_drop: bool,
}

pub struct Topology {
    pub composites: Vec<Composite>,
    pub ids: FxHashSet<DefId>,
}

impl Topology {
    /// Does `ty` contain a composite type anywhere (e.g. `&Yaml`, `&[Yaml]`, `Option<Box<Yaml>>`)?
    pub fn mentions_composite(&self, ty: Ty<'_>) -> bool {
        ty.walk().any(|arg| {
            arg.as_type().is_some_and(|t| match t.kind() {
                ty::Adt(adt, _) => self.ids.contains(&adt.did()),
                _ => false,
            })
        })
    }
}

pub fn find(tcx: TyCtxt<'_>) -> Topology {
    // 1. Every struct, enum and union defined in this crate.
    let adts: Vec<DefId> = tcx
        .hir_crate_items(())
        .definitions()
        .filter(|&d| matches!(tcx.def_kind(d), DefKind::Struct | DefKind::Enum | DefKind::Union))
        .map(|d| d.to_def_id())
        .collect();
    let index: FxHashMap<DefId, usize> = adts.iter().enumerate().map(|(i, &d)| (d, i)).collect();

    // 2. Edges: field of A mentions B.
    let mut edges: Vec<Vec<(String, DefId)>> = vec![Vec::new(); adts.len()];
    for (i, &adt) in adts.iter().enumerate() {
        let def = tcx.adt_def(adt);
        for variant in def.variants() {
            for field in &variant.fields {
                let ty = tcx.type_of(field.did).instantiate_identity().skip_normalization();
                let label = if def.is_enum() {
                    format!("{}.{}: {}", variant.name, field.name, ty)
                } else {
                    format!("{}: {}", field.name, ty)
                };
                for target in local_types_in(tcx, ty) {
                    edges[i].push((label.clone(), target));
                }
            }
        }
    }

    // 3. Types on a cycle are composite.
    let succ: Vec<Vec<usize>> = edges
        .iter()
        .map(|es| es.iter().filter_map(|(_, t)| index.get(t).copied()).collect())
        .collect();
    let mut composites = Vec::new();
    for cycle in scc::tarjan(&succ) {
        if !scc::is_cycle(&cycle, &succ) {
            continue;
        }
        for &i in &cycle {
            let on_cycle = |t: &DefId| index.get(t).is_some_and(|j| cycle.contains(j));
            composites.push(Composite {
                def_id: adts[i],
                edges: edges[i].iter().filter(|(_, t)| on_cycle(t)).cloned().collect(),
                custom_drop: tcx.adt_destructor(adts[i]).is_some(),
            });
        }
    }
    let ids = composites.iter().map(|c| c.def_id).collect();
    Topology { composites, ids }
}

/// The types of this crate that appear anywhere inside `ty`.
fn local_types_in<'tcx>(tcx: TyCtxt<'tcx>, ty: Ty<'tcx>) -> Vec<DefId> {
    let mut out = Vec::new();
    for arg in ty.walk() {
        let Some(t) = arg.as_type() else { continue };
        match t.kind() {
            ty::Adt(adt, _) if adt.did().is_local() => out.push(adt.did()),
            // `Box<dyn Trait>`: any local type implementing Trait can sit here.
            ty::Dynamic(preds, ..) => {
                if let Some(trait_id) = preds.principal_def_id() {
                    for imp in tcx.all_impls(trait_id) {
                        if let ty::Adt(adt, _) = tcx.type_of(imp).instantiate_identity().skip_normalization().kind()
                            && adt.did().is_local()
                        {
                            out.push(adt.did());
                        }
                    }
                }
            }
            _ => {}
        }
    }
    out
}
