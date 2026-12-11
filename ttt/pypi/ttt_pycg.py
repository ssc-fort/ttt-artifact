#!/usr/bin/env python3
"""ttt_pycg.py — TTT (Topology / Traversal / Trigger) analyzer for a Python package.

Reconstruction of the original analyzer (its source was lost when the `spikes/` tree was deleted and
had never been committed). It implements the TTT model of Rasheed, Dietrich & Tahir ("Caught in the
Web: DoS Vulnerabilities in Parsers for Structured Data", ESORICS 2021) for a Python package:

  TOPOLOGY  — self-referential *composite* types: a type that (transitively) contains itself, so a
              crafted input can nest arbitrarily deep.
  TRAVERSAL — methods that recurse over such a composite (a deeply nested input drives unbounded
              recursion / super-linear work).
  TRIGGER   — traversals reachable from a chosen entry function (the public parse/decode API), i.e.
              the ones an attacker can actually reach with input.

Python is dynamically typed, so composites are *inferred* (hence `--infer-topology`): the analyzer
builds a class/attribute model and an approximate call graph with the standard-library `ast` module,
and — when it is importable on the running interpreter — augments the call graph with **PyCG**
(`pip install pycg==0.0.7`). PyCG is OPTIONAL: if it is missing or fails (it targets older CPython
ASTs), the AST-only call graph is used and the analysis still runs.

NOTE: because the pre-loss `results/findings.json` files were produced by the original tool, re-running
this reconstruction may yield slightly different counts. The report layout and the findings.json schema
(`composites` / `traversals` / `triggeredTraversals`) are unchanged, so everything downstream still
works.

CLI (unchanged from the original, as called by experiments/*/pypi/*/run-ttt.sh):
  python ttt_pycg.py --package <dir> [--infer-topology] [--entry-func NAME ...]
                     [--emit-json OUT] [--max-files N]
"""
import argparse
import ast
import json
import os
import sys
import time
from collections import defaultdict, deque


# ---------------------------------------------------------------------------------------------------
# Package discovery + module-qualified naming (root/foo/bar.py -> "foo.bar", methods -> "foo.Bar.m")
# ---------------------------------------------------------------------------------------------------
def discover(pkg, max_files):
    files = []
    for dp, dn, fn in os.walk(pkg):
        dn[:] = [d for d in dn if d not in ("__pycache__", ".git", "tests", "test", "testing")]
        for f in fn:
            if f.endswith(".py"):
                files.append(os.path.join(dp, f))
    files.sort()
    return files[:max_files] if max_files else files


def module_name(pkg, path):
    rel = os.path.relpath(path, pkg)
    rel = rel[:-3] if rel.endswith(".py") else rel
    parts = [p for p in rel.split(os.sep) if p]
    if parts and parts[-1] == "__init__":
        parts = parts[:-1]
    return ".".join(parts)


# ---------------------------------------------------------------------------------------------------
# Build the model: classes, methods, module-level functions, and self.<attr> assignments.
# ---------------------------------------------------------------------------------------------------
def build_model(pkg, files):
    classes = {}                       # class_fqn -> {module,name,bases,methods{name:fi},attrs{attr:(kind,comp)}}
    functions = {}                     # fqn -> fi{fqn,module,cls,name,node}
    class_by_short = defaultdict(list) # "Container" -> [class_fqn, ...]
    func_short = defaultdict(list)     # "append"   -> [owner_fqn, ...]

    def add_func(node, mod, cls_fqn):
        owner = cls_fqn if cls_fqn else mod
        fqn = (owner + "." + node.name) if owner else node.name
        fi = {"fqn": fqn, "module": mod, "cls": cls_fqn, "name": node.name, "node": node}
        functions[fqn] = fi
        func_short[node.name].append(fqn)
        return fi

    for path in files:
        try:
            tree = ast.parse(open(path, encoding="utf-8", errors="ignore").read())
        except (SyntaxError, ValueError):
            continue
        mod = module_name(pkg, path)
        for node in ast.walk(tree):
            if isinstance(node, ast.ClassDef):
                cfqn = (mod + "." + node.name) if mod else node.name
                info = {"module": mod, "name": node.name,
                        "bases": {b.id for b in node.bases if isinstance(b, ast.Name)},
                        "methods": {}, "attrs": {}}
                for item in node.body:
                    if isinstance(item, (ast.FunctionDef, ast.AsyncFunctionDef)):
                        info["methods"][item.name] = add_func(item, mod, cfqn)
                classes[cfqn] = info
                class_by_short[node.name].append(cfqn)
        # module-level functions (not nested inside a class)
        for node in tree.body:
            if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)):
                add_func(node, mod, None)

    # infer self.<attr> = <rhs> assignments on each class (for FIELD / COLLECTION composites)
    for cfqn, info in classes.items():
        for fi in info["methods"].values():
            for n in ast.walk(fi["node"]):
                if not isinstance(n, ast.Assign):
                    continue
                for tgt in n.targets:
                    if not (isinstance(tgt, ast.Attribute) and isinstance(tgt.value, ast.Name)
                            and tgt.value.id == "self"):
                        continue
                    rhs = n.value
                    is_coll = isinstance(rhs, (ast.List, ast.Dict, ast.Set)) or (
                        isinstance(rhs, ast.Call) and isinstance(rhs.func, ast.Name)
                        and rhs.func.id in ("list", "dict", "set", "tuple", "deque", "OrderedDict"))
                    is_self_ctor = (isinstance(rhs, ast.Call) and isinstance(rhs.func, ast.Name)
                                    and rhs.func.id == info["name"])
                    if is_self_ctor:
                        info["attrs"].setdefault(tgt.attr, ("FIELD", cfqn))
                    elif is_coll:
                        info["attrs"].setdefault(tgt.attr, ("COLLECTION", cfqn))
    return classes, functions, class_by_short, func_short


# ---------------------------------------------------------------------------------------------------
# Approximate call graph. Each function -> (resolved callee fqns, unresolved obj.<name> dispatch names).
# Optionally merge PyCG's edges when it is importable.
# ---------------------------------------------------------------------------------------------------
def resolve_calls(fi, classes, functions, class_by_short, func_short):
    resolved, dispatch = set(), set()
    cls = fi["cls"]
    clsinfo = classes.get(cls) if cls else None
    mod = fi["module"]
    for n in ast.walk(fi["node"]):
        if not isinstance(n, ast.Call):
            continue
        f = n.func
        if isinstance(f, ast.Attribute):
            if isinstance(f.value, ast.Name) and f.value.id == "self" and clsinfo and f.attr in clsinfo["methods"]:
                resolved.add(cls + "." + f.attr)
            else:
                dispatch.add(f.attr)                     # obj.method(...) — dynamic dispatch
        elif isinstance(f, ast.Name):
            nm = f.id
            same_mod = (mod + "." + nm) if mod else nm
            if same_mod in functions:
                resolved.add(same_mod)
            elif nm in class_by_short:                   # constructor call Foo(...)
                for c in class_by_short[nm]:
                    for m in ("__init__", "__new__"):
                        if m in classes.get(c, {}).get("methods", {}):
                            resolved.add(c + "." + m)
            elif len(func_short.get(nm, [])) == 1:
                resolved.add(func_short[nm][0])
            else:
                dispatch.add(nm)
    return resolved, dispatch


def try_pycg_edges(pkg, files):
    """Return {caller_fqn: set(callee_fqn)} from PyCG, or {} if PyCG is unavailable/fails/too slow.

    PyCG is *optional* augmentation and can loop for a very long time on some packages (e.g.
    ion-python), so it runs under a hard wall-clock timeout (TTT_PYCG_TIMEOUT seconds, default 25).
    Set TTT_NO_PYCG=1 to skip it entirely and use the AST call graph alone.
    """
    if os.environ.get("TTT_NO_PYCG"):
        return {}
    try:
        from pycg.pycg import CallGraphGenerator
    except Exception:
        return {}

    import signal
    class _Timeout(Exception):
        pass
    have_alarm = False
    try:                                              # SIGALRM only exists on Unix + main thread
        signal.signal(signal.SIGALRM, lambda *_: (_ for _ in ()).throw(_Timeout()))
        signal.alarm(int(os.environ.get("TTT_PYCG_TIMEOUT", "25")))
        have_alarm = True
    except (ValueError, AttributeError, OSError):
        have_alarm = False
    try:
        cg = CallGraphGenerator(files, pkg, -1, "call-graph")
        cg.analyze()
        raw = cg.output()
        edges = defaultdict(set)
        for caller, callees in raw.items():
            edges[caller].update(callees)
        return edges
    except _Timeout:
        sys.stderr.write("note: PyCG exceeded {}s — falling back to the AST call graph.\n".format(
            os.environ.get("TTT_PYCG_TIMEOUT", "25")))
        return {}
    except Exception:
        return {}
    finally:
        if have_alarm:
            try:
                signal.alarm(0)
                signal.signal(signal.SIGALRM, signal.SIG_DFL)
            except Exception:
                pass


# ---------------------------------------------------------------------------------------------------
# TTT inference
# ---------------------------------------------------------------------------------------------------
def sccs(graph):
    """Tarjan SCCs over {node:set(nodes)} — used to catch mutual recursion (multi-node cycles)."""
    index = {}; low = {}; onstack = {}; stack = []; out = []; counter = [0]
    def strong(v):
        index[v] = low[v] = counter[0]; counter[0] += 1
        stack.append(v); onstack[v] = True
        for w in graph.get(v, ()):
            if w not in index:
                strong(w); low[v] = min(low[v], low[w])
            elif onstack.get(w):
                low[v] = min(low[v], index[w])
        if low[v] == index[v]:
            comp = []
            while True:
                w = stack.pop(); onstack[w] = False; comp.append(w)
                if w == v:
                    break
            out.append(comp)
    sys.setrecursionlimit(max(10000, sys.getrecursionlimit()))
    for v in list(graph):
        if v not in index:
            try:
                strong(v)
            except RecursionError:
                pass
    return out


def owner_type(fi):
    return fi["cls"] if fi["cls"] else fi["module"]


def short(fqn):
    return fqn.rsplit(".", 1)[-1] if fqn else fqn


def analyze(pkg, entry_funcs, infer_topology, max_files):
    files = discover(pkg, max_files)
    classes, functions, class_by_short, func_short = build_model(pkg, files)

    # per-function resolved/dispatch call sets
    for fi in functions.values():
        fi["_res"], fi["_disp"] = resolve_calls(fi, classes, functions, class_by_short, func_short)

    pycg = try_pycg_edges(pkg, files)          # optional precise edges

    # combined call graph (resolved + dispatch-expanded + pycg), restricted to package nodes
    graph = defaultdict(set)
    for fqn, fi in functions.items():
        graph[fqn] |= {c for c in fi["_res"] if c in functions}
        for nm in fi["_disp"]:
            graph[fqn].update(func_short.get(nm, []))
        graph[fqn] |= {c for c in pycg.get(fqn, ()) if c in functions}

    # --- TRAVERSAL: recursive methods over a composite -------------------------------------------
    traversals = {}                            # fqn -> flowConfirmed(bool)
    for fqn, fi in functions.items():
        if fqn in fi["_res"] or fqn in graph.get(fqn, ()):   # direct self-recursion (resolved)
            traversals[fqn] = True
        elif fi["name"] in fi["_disp"]:                      # obj.<same-name>(...) descent (inferred)
            traversals.setdefault(fqn, False)
    for comp in sccs(graph):                                 # mutual recursion -> confirmed
        if len(comp) > 1:
            for fqn in comp:
                traversals[fqn] = True

    # --- TOPOLOGY: composites --------------------------------------------------------------------
    owners = []                                # composite component types, in first-seen order
    seen = set()
    for fqn in traversals:
        t = owner_type(functions[fqn])
        if t and t not in seen:
            seen.add(t); owners.append(t)

    field_comps, inferred_comps = [], []
    for t in owners:
        info = classes.get(t)
        if info:
            for attr, (kind, comp) in info["attrs"].items():
                field_comps.append({"container": t, "component": comp, "intermediate": None,
                                    "field": attr, "kind": kind})
        if infer_topology:
            inferred_comps.append({"container": t, "component": t, "intermediate": None,
                                   "field": "(inferred: recursive self/param descent)", "kind": "INFERRED"})
    composites = field_comps + inferred_comps

    # --- METHODS with a composite-typed parameter ------------------------------------------------
    methods_comp = []
    for t in owners:
        info = classes.get(t)
        if info:
            methods_comp.extend(m["fqn"] for m in info["methods"].values())   # `self` is composite-typed
        else:                                                                 # module composite
            methods_comp.extend(fqn for fqn, fi in functions.items()
                                if fi["cls"] is None and fi["module"] == t)

    # --- TRIGGER: traversals reachable from an entry function ------------------------------------
    starts = set()
    for e in entry_funcs:
        starts.update(fqn for fqn, fi in functions.items() if fi["name"] == e)   # function/method named e
        for cfqn in class_by_short.get(e, []):                                    # class e -> its methods
            starts.update(m["fqn"] for m in classes[cfqn]["methods"].values())
    trav_set = set(traversals)
    best = {}                                  # method -> (entryPoint, callPathLength) shortest
    for s in starts:
        dist = {s: 0}; q = deque([s])
        while q:
            u = q.popleft()
            for v in graph.get(u, ()):
                if v not in dist:
                    dist[v] = dist[u] + 1; q.append(v)
        for tfqn in trav_set:
            if tfqn in dist and (tfqn not in best or dist[tfqn] < best[tfqn][1]):
                best[tfqn] = (s, dist[tfqn])
    triggered = [{"method": m, "entryPoint": ep, "callPathLength": d} for m, (ep, d) in best.items()]

    trav_list = [{"method": fqn, "componentType": owner_type(functions[fqn]),
                  "flowConfirmed": conf} for fqn, conf in traversals.items()]
    return dict(target=os.path.basename(pkg.rstrip("/")) or pkg, composites=composites,
                methods=methods_comp, traversals=trav_list, triggered=triggered)


# ---------------------------------------------------------------------------------------------------
# Report + JSON (unchanged format)
# ---------------------------------------------------------------------------------------------------
def render(res, ms):
    L = ["=" * 66, "TTT analysis report: {}".format(res["target"]),
         "time: {:.1f} s".format(ms / 1000.0), "=" * 66, ""]
    comps, meths, travs, trig = res["composites"], res["methods"], res["traversals"], res["triggered"]
    L.append("TOPOLOGY  — composites (self-referential many-to-many types)  [{}]".format(len(comps)))
    for c in comps:
        L.append("  {} -> {} [{}] (field {})   [{} <: {}]".format(
            short(c["container"]), short(c["component"]), c["kind"], c["field"],
            c["container"], c["component"]))
    L.append("\nMETHODS with a composite-typed parameter  [{}]".format(len(meths)))
    for m in meths:
        L.append("  {}".format(m))
    L.append("\nTRAVERSAL — recursive methods over a composite (flow-confirmed)  [{}]".format(len(travs)))
    for t in travs:
        L.append("  {}   (component {}) [{}]".format(
            t["method"], short(t["componentType"]), "confirmed" if t["flowConfirmed"] else "unconfirmed"))
    L.append("\nTRIGGER   — traversals reachable from the entry point  [{}]".format(len(trig)))
    for g in trig:
        L.append("  {}   reachable from {}  (call path {})".format(
            g["method"], short(g["entryPoint"]), g["callPathLength"]))
    return "\n".join(L)


def main(argv):
    ap = argparse.ArgumentParser(description="TTT (Topology/Traversal/Trigger) analyzer for a Python package.")
    ap.add_argument("--package", required=True, help="path to the installed package source directory")
    ap.add_argument("--entry-func", action="append", default=[], dest="entry_funcs",
                    help="entry function/method/class name (repeatable) for the TRIGGER phase")
    ap.add_argument("--infer-topology", action="store_true",
                    help="infer self-referential composites from recursion (default for dynamic Python)")
    ap.add_argument("--emit-json", help="write findings JSON to this path")
    ap.add_argument("--max-files", type=int, default=0, help="cap number of .py files analysed (0 = all)")
    a = ap.parse_args(argv[1:])
    if not os.path.isdir(a.package):
        ap.error("--package must be a directory: {}".format(a.package))

    t0 = time.time()
    res = analyze(a.package, a.entry_funcs, a.infer_topology, a.max_files)
    ms = int((time.time() - t0) * 1000)

    sys.stdout.write(render(res, ms) + "\n\n")
    sys.stdout.write("{:<24} time={:>5.1f}s  topology={:<5} methods(composite)={:<5} "
                     "traversals={:<4} triggered={}  \n".format(
                        res["target"], ms / 1000.0, len(res["composites"]),
                        len(res["methods"]), len(res["traversals"]), len(res["triggered"])))
    if a.emit_json:
        os.makedirs(os.path.dirname(os.path.abspath(a.emit_json)), exist_ok=True)
        with open(a.emit_json, "w", encoding="utf-8") as f:
            json.dump({"target": res["target"], "analysisMillis": ms,
                       "composites": res["composites"],
                       "traversals": res["traversals"],
                       "triggeredTraversals": res["triggered"]}, f, indent=2)
        sys.stdout.write("wrote findings JSON to {}\n".format(os.path.abspath(a.emit_json)))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
