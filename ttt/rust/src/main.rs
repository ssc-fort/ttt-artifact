//! `ttt`: the Topology-Traversal-Trigger analysis for one Rust crate.
//!
//! Cargo runs this program instead of `rustc` (via RUSTC_WORKSPACE_WRAPPER).
//! It compiles the crate as usual and, once type checking is done, inspects
//! the compiler's MIR to find:
//!   topology.rs   types that can contain themselves
//!   callgraph.rs  who calls whom (dispatch.rs: calls the compiler cannot resolve)
//!   traversal.rs  recursive cycles in the call graph, and whether they descend into a value
//!   trigger.rs    which cycles the public API can reach
//!   conditions.rs where each cycle recurses and the conditions that might stop it (for an LLM)
//!   report.rs     writes <crate>.json and <crate>.txt into $TTT_OUT
#![feature(rustc_private)]

extern crate rustc_data_structures;
extern crate rustc_driver;
extern crate rustc_hir;
extern crate rustc_interface;
extern crate rustc_middle;
extern crate rustc_span;
extern crate rustc_type_ir;

mod callgraph;
mod conditions;
mod dispatch;
mod report;
mod scc;
mod topology;
mod traversal;
mod trigger;

use rustc_driver::{Callbacks, Compilation};
use rustc_middle::ty::TyCtxt;

/// Runs the analysis after the compiler has type-checked the crate.
struct Analyse;

impl Callbacks for Analyse {
    fn after_analysis<'tcx>(
        &mut self,
        _compiler: &rustc_interface::interface::Compiler,
        tcx: TyCtxt<'tcx>,
    ) -> Compilation {
        let topology = topology::find(tcx);
        let calls = callgraph::build(tcx);
        let recursions = traversal::find(tcx, &calls, &topology);
        let triggers = trigger::find(tcx, &calls, &recursions);
        report::write(tcx, &calls, &topology, &recursions, &triggers);
        Compilation::Continue
    }
}

/// Compiles without analysing (used for build scripts).
struct PassThrough;
impl Callbacks for PassThrough {}

fn main() -> std::process::ExitCode {
    let mut args: Vec<String> = std::env::args().collect();

    // Cargo calls a wrapper as `ttt /path/to/rustc <rustc args>`; drop the rustc path.
    if args.get(1).is_some_and(|a| a.ends_with("rustc")) {
        args.remove(1);
    }

    let crate_name = args
        .iter()
        .position(|a| a == "--crate-name")
        .and_then(|i| args.get(i + 1));
    let analyse = crate_name.is_some_and(|name| name != "build_script_build");

    // Our nightly may deny lints the crate's own compiler allowed; we only read
    // the code, so lints must not stop the build.
    if analyse && !args.iter().any(|a| a.starts_with("--cap-lints")) {
        args.push("--cap-lints=warn".into());
    }

    rustc_driver::catch_with_exit_code(|| {
        if analyse {
            rustc_driver::compiler_entrypoint(&args, &mut Analyse)
        } else {
            rustc_driver::compiler_entrypoint(&args, &mut PassThrough)
        }
    })
}
