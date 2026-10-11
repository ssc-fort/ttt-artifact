# Can we replace Soot with SootUp?

**Short answer: yes — the analysis ports cleanly, with one real gap to engineer around.**
The pragmatic-first TTT analysis maps onto SootUp's `View`/call-graph/Jimple APIs almost
one-to-one, and SootUp is the better long-term base (Soot is effectively in maintenance mode).
The single feature this codebase relies on that SootUp does **not** expose is the **generic
field signature** (`Map<COSName,COSBase>`), which `CompositeDetector` parses to recover a
collection's element type. That is recoverable with a small ASM side-pass or by structural
inference, so it is a cost, not a blocker.

This assessment is based on the current SootUp documentation and API (2.0.0-SNAPSHOT / latest,
mid-2026) and the ServiceNow "SootUp vs. Soot" evaluation (Nov 2024).

---

## Feature-by-feature parity for what this project needs

| Capability the TTT analysis uses | Soot (current impl) | SootUp | Port verdict |
|---|---|---|---|
| Program container | `Scene.v()` singleton | `JavaView` over `AnalysisInputLocation`s (no singletons) | Mechanical rewrite |
| Load library + JDK | `process_dir` + `prepend_classpath` | `JavaClassPathAnalysisInputLocation` + `DefaultRuntimeAnalysisInputLocation` | Equivalent, cleaner |
| Type hierarchy / subtype test | `FastHierarchy.canStoreType` | `view.getTypeHierarchy()` — `subtypesOf`/`superClassesOf` (Stream) | Implement a small `isSubtype` helper |
| Field type | `SootField.getType()` | `JavaSootField.getType()` | Direct equivalent |
| **Generic field signature** | `field.getTag("SignatureTag")` → `Map<K,V>` args | **not exposed** (only erased `getType()`) | **Gap — needs workaround (see below)** |
| Call graph (CHA) | `CHATransformer` + `Scene.getCallGraph()` | `new ClassHierarchyAnalysisAlgorithm(view).initialize(entryPoints)` | Direct equivalent |
| Call-graph edges | `edgesOutOf` (per call site) | `callsFrom`/`callsTo` (per method signature) | Fine — we recover call sites from bodies anyway |
| Entry points | `Scene.setEntryPoints(List<SootMethod>)` | `List<MethodSignature>` passed to `initialize(...)` | Direct equivalent |
| Recursion / SCC | Tarjan over `CallGraph` (our code) | Tarjan over `callsFrom` (unchanged algorithm) | Reuse as-is |
| Jimple bodies (flow check) | `retrieveActiveBody()`, `Unit`, `AssignStmt`, `InstanceFieldRef`, `CastExpr`, invoke exprs | `getBody()`, `Stmt`, `JAssignStmt`, `JInstanceFieldRef`, `JCastExpr`, `AbstractInvokeExpr` | 1:1 rename; SootUp IR is immutable and cleaner |
| Missing dependencies | `set_allow_phantom_refs(true)` | classes simply absent from the `View` (`Optional.empty`) | Handle `Optional`; arguably more robust |
| **Points-to (the refinement)** | Spark (built in) | **Qilin** integration (documented in current SootUp) | Available now, but a heavier integration than Spark |

## Where each source file lands

| File | Change needed |
|---|---|
| `model/*` (`Composite`, `Traversal`, `Trigger`, `Report`) | Swap `SootClass`/`SootField`/`SootMethod` for `sootup.core.model.*` and `MethodSignature`. Otherwise unchanged. |
| `detect/Types.java` | Re-implement `isSubtype` on `TypeHierarchy`; `isContainerType` on `ClassType`. **`componentClasses` loses the `SignatureTag` source** — replace with the ASM side-pass or structural inference. |
| `detect/CompositeDetector.java` | Logic identical; only the field/type accessors and the generic-signature source change. |
| `detect/CallGraphModel.java` | **Unchanged algorithm.** Retarget `succ()` from `cg.edgesOutOf(...).tgt()` to `cg.callsFrom(sig)`; nodes become `MethodSignature`. Tarjan/BFS as-is (already validated in isolation). |
| `detect/TraversalDetector.java` | Rename Jimple classes (`AssignStmt`→`JAssignStmt`, `InstanceFieldRef`→`JInstanceFieldRef`, etc.); body via `getBody().getStmts()`, params via `getParameterLocals()`. Same taint fixpoint. |
| `detect/TriggerDetector.java` | Unchanged except node type (`MethodSignature`). |
| `TTTAnalysis.java` | Rewrite `configureSoot()` → build a `JavaView`; replace `CHATransformer` with `ClassHierarchyAnalysisAlgorithm`; entry points as `MethodSignature`s. |
| `samples/**`, `tools/**`, payloads | **No change** — they are analysis *targets*/inputs, independent of the framework. |

Estimated effort: **~1.5–3 days** for the pragmatic-first port (the bulk is the generic-signature
workaround and the `configureSoot`/hierarchy rewrite); the Qilin-based points-to refinement is a
larger, separate piece.

---

## The one real gap: generic field signatures

`CompositeDetector` needs the element type of a collection field — e.g. that PDFBox's
`COSDictionary.items` is a `Map<COSName, COSBase>`, which is how it discovers the component
type `COSBase` and the relation `COSDictionary <: COSBase`. Soot exposes this via the bytecode
`Signature` attribute (`SignatureTag`); we verified it is present in the fixtures' bytecode.

SootUp's `JavaSootField` exposes only the **erased** type (`getType()` → `Map`), plus modifiers,
annotations and position — **no generic signature**. Three ways to close the gap:

1. **ASM side-pass (recommended).** SootUp already uses ASM as its bytecode frontend. Run a tiny
   `ClassVisitor`/`FieldVisitor` over the same classpath to read each field's generic `Signature`
   and build a `field → element-types` map, then feed that into `CompositeDetector`. Keeps the
   current logic intact; ~half a day.
2. **Structural inference (no generics).** Recover the element type from usage: the parameter
   types of the container's `add`/`put` methods and the cast types on values loaded out of the
   field. Works for the paper's cases (`COSDictionary.put(COSName, COSBase)` reveals `COSBase`)
   and needs no generic metadata, but is more code and slightly less precise.
3. **Points-to (the principled route).** With Qilin, determine the field's element abstractions
   directly from the heap model — this is actually how the paper's Doop analysis established the
   association edges. Best precision, highest integration cost.

Note that *direct* self-referential composites (e.g. Batik's `Node parent` / `List<Node>`
children, where the field type already names `Node`) need **no** generic info and port with zero
loss. Only the collection-of-supertype cases (PDFBox `Map`, SnakeYAML `List`) depend on the gap.

## Maturity caveats (from the ServiceNow evaluation, still largely current)

- Some `BodyInterceptor`s are buggy or unimplemented (`TypeAssigner`, `LocalSplitter`); use a
  curated interceptor list. We only *read* bodies, so this is low-risk for us.
- The call graph historically collapsed duplicate call-site edges; recent versions attach
  invoking line numbers to edges. We recover call sites from bodies regardless.
- The API has had breaking changes between minor versions (1.2 → 1.3), and Javadoc is still
  partial — pin a version.

## Recommendation

- **If the goal is a durable, modern tool:** port to SootUp. It is the actively-developed
  successor, faster, and far cleaner to program against. Do the pragmatic-first port with the
  **ASM side-pass** for generic signatures, then layer the **Qilin** points-to refinement.
- **If the goal is fastest path to results today, or you want built-in Spark points-to now:**
  stay on Soot (the current implementation). Everything, including the documented refinement,
  works with no gaps.

A pragmatic middle path: keep the framework behind the existing `detect/*` interfaces
(`Types`, `CallGraphModel`) so a Soot and a SootUp backend can coexist and be compared on the
same libraries — which is itself a nice validation of both.

## Sources

- SootUp vs. Soot — Is the New Static Analysis Library Ready for Use? (ServiceNow Security Lab, 2024-11-12): <https://securitylab.servicenow.com/research/2024-11-12-sootup-vs-soot/>
- SootUp — Call Graph Construction: <https://soot-oss.github.io/SootUp/latest/callgraphs/>
- SootUp — Incorporate Pointer Analysis (Qilin): <https://soot-oss.github.io/SootUp/latest/qilin/>
- SootUp — TypeHierarchy: <https://soot-oss.github.io/SootUp/latest/typehierarchy/>
- SootUp — `JavaSootField` API (2.0.0-SNAPSHOT): <https://soot-oss.github.io/SootUp/apidocs/sootup/java/core/JavaSootField.html>
- SootUp: A Redesign of the Soot Static Analysis Framework (TACAS 2024): <https://link.springer.com/chapter/10.1007/978-3-031-57246-3_13>
