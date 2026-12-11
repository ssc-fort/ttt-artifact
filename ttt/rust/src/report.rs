//! REPORT: writes <crate>.json (for scripts) and <crate>.txt (for people) into $TTT_OUT.

use serde::Serialize;

use rustc_hir::def_id::LOCAL_CRATE;
use rustc_middle::ty::TyCtxt;

use crate::callgraph::CallGraph;
use crate::conditions;
use crate::topology::Topology;
use crate::traversal::{Kind, Recursion};
use crate::trigger::{self, Trigger};

#[derive(Serialize)]
struct Report {
    krate: String,
    composite_types: Vec<CompositeOut>,
    recursions: Vec<RecursionOut>,
}

#[derive(Serialize)]
struct CompositeOut {
    name: String,
    /// "field: type -> target"
    cycle_via: Vec<String>,
    /// Kind C: does freeing a deep value recurse?
    drop: &'static str,
    returned_by_public: Vec<String>,
}

#[derive(Serialize)]
struct RecursionOut {
    kind: &'static str,
    functions: Vec<String>,
    evidence: Option<String>,
    /// None: the public API does not reach this cycle
    trigger: Option<TriggerOut>,
    /// where the recursion happens and what might stop it (for an LLM to judge)
    sites: Vec<SiteOut>,
    conditions_in_callees: Vec<String>,
}

#[derive(Serialize)]
struct SiteOut {
    function: String,
    source: String,
    recursive_calls: Vec<String>,
    conditions: Vec<String>,
}

#[derive(Serialize)]
struct TriggerOut {
    entry_takes_input: bool,
    path: Vec<String>,
}

pub fn write(
    tcx: TyCtxt<'_>,
    calls: &CallGraph,
    topology: &Topology,
    recursions: &[Recursion],
    triggers: &[Option<Trigger>],
) {
    let name = |f: usize| tcx.def_path_str(calls.fns[f]);

    let composite_types = topology
        .composites
        .iter()
        .map(|c| CompositeOut {
            name: tcx.def_path_str(c.def_id),
            cycle_via: c.edges.iter().map(|(field, t)| format!("{field} -> {}", tcx.def_path_str(*t))).collect(),
            drop: if c.custom_drop { "custom Drop impl (check whether it is iterative)" } else { "compiler-generated, recursive" },
            returned_by_public: trigger::returning(tcx, calls, c.def_id).into_iter().map(name).collect(),
        })
        .collect();

    let mut recursions_out: Vec<RecursionOut> = recursions
        .iter()
        .zip(triggers)
        .map(|(r, t)| (r, t, conditions::find(tcx, calls, r)))
        .map(|(r, t, c)| RecursionOut {
            kind: match r.kind {
                Kind::ChildPassing => "A: child-passing traversal",
                Kind::Other => "B: other recursion (e.g. recursive descent)",
            },
            functions: r.fns.iter().map(|&f| name(f)).collect(),
            evidence: r.evidence.clone(),
            trigger: t.as_ref().map(|t| TriggerOut {
                entry_takes_input: t.takes_input,
                path: t.path.iter().map(|&f| name(f)).collect(),
            }),
            sites: c
                .sites
                .into_iter()
                .map(|s| SiteOut {
                    function: name(s.function),
                    source: s.source,
                    recursive_calls: s.recursive_calls,
                    conditions: s.conditions,
                })
                .collect(),
            conditions_in_callees: c.in_callees,
        })
        .collect();
    // most interesting first: triggered by input, then child-passing
    recursions_out.sort_by_key(|r| {
        (
            !r.trigger.as_ref().is_some_and(|t| t.entry_takes_input),
            r.trigger.is_none(),
            !r.kind.starts_with('A'),
        )
    });

    let report = Report {
        krate: tcx.crate_name(LOCAL_CRATE).to_string(),
        composite_types,
        recursions: recursions_out,
    };

    let dir = std::env::var("TTT_OUT").unwrap_or_else(|_| ".".into());
    let base = std::path::Path::new(&dir).join(&report.krate);
    std::fs::write(base.with_extension("json"), serde_json::to_string_pretty(&report).unwrap())
        .expect("cannot write json report");
    std::fs::write(base.with_extension("txt"), text(&report)).expect("cannot write text report");
}

fn text(r: &Report) -> String {
    let mut s = format!("crate {}\n\nTOPOLOGY: types that can contain themselves\n", r.krate);
    if r.composite_types.is_empty() {
        s += "  (none)\n";
    }
    for c in &r.composite_types {
        s += &format!("  {}\n", c.name);
        for via in &c.cycle_via {
            s += &format!("      via {via}\n");
        }
        s += &format!("      drop: {}\n", c.drop);
        if !c.returned_by_public.is_empty() {
            let shown: Vec<&str> = c.returned_by_public.iter().take(5).map(|n| n.as_str()).collect();
            let more = c.returned_by_public.len().saturating_sub(5);
            let more = if more > 0 { format!(" (+{more} more in the json)") } else { String::new() };
            s += &format!("      returned by public: {}{more}\n", shown.join(", "));
        }
    }

    s += "\nTRAVERSAL + TRIGGER: recursive cycles\n";
    for (i, rec) in r.recursions.iter().enumerate() {
        s += &format!("  #{} [{}]\n", i + 1, rec.kind);
        if let Some(e) = &rec.evidence {
            s += &format!("      evidence: {e}\n");
        }
        match &rec.trigger {
            Some(t) => {
                let input = if t.entry_takes_input { "input-taking entry" } else { "public entry" };
                s += &format!("      trigger ({input}): {}\n", t.path.join(" -> "));
            }
            None => s += "      trigger: none (not reachable from the public API)\n",
        }
        // big cycles (serde) are listed in full in the json only
        for site in rec.sites.iter().take(MAX_SITES) {
            s += &format!("      {}  ({})\n", site.function, site.source);
            for call in &site.recursive_calls {
                s += &format!("          recurses at  {call}\n");
            }
            for cond in &site.conditions {
                s += &format!("          condition    {cond}\n");
            }
        }
        if rec.sites.len() > MAX_SITES {
            s += &format!("      (+{} more functions in the json)\n", rec.sites.len() - MAX_SITES);
        }
        for cond in rec.conditions_in_callees.iter().take(MAX_SITES) {
            s += &format!("          in callee    {cond}\n");
        }
        if rec.conditions_in_callees.len() > MAX_SITES {
            s += &format!("          (+{} more callee conditions in the json)\n", rec.conditions_in_callees.len() - MAX_SITES);
        }
    }
    s
}

const MAX_SITES: usize = 8;
