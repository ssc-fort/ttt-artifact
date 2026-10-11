package ttt

import (
	"fmt"
	"go/token"
	"go/types"
	"sort"

	"golang.org/x/tools/go/ssa"
)

// BufferTraversal is a recursion whose descent is driven by a value decoded from
// the input bytes rather than by a pointer on the heap.
//
// This has no counterpart in the paper, and sfnt is why it exists. The paper's
// Topology is heap-typed: it looks for a container type holding its own supertype.
// Go parsers written for speed frequently never build that object graph at all —
// they keep the input as a []byte and follow references by re-reading it at an
// offset named in the data. golang.org/x/image/font/sfnt resolves a composite
// glyph's components this way, so its glyph recursion is invisible to the type
// graph while still admitting a shared-node DAG: N components may all name the
// same child glyph index, and the parser re-expands each one.
//
// The many-to-many topology is real; it just lives in the file format instead of
// the heap. The detector for it is a taint from a []byte parameter to an argument
// of the recursive call.
type BufferTraversal struct {
	Func      *ssa.Function
	Via       string // how the input reaches the recursive call
	Triggered bool
	Pos       token.Position
	Sites     []string // where the input-derived index is resolved against a table
}

// TaintDrop records a call site where the taint fixpoint below gave up because
// Common().StaticCallee() was nil *while at least one argument already carried
// input-derived taint*.
//
// This is the false-negative exposure of the analysis, and it is not the same
// thing as the overall dynamic-dispatch rate: a dropped site only costs a
// finding if it sits on a live chain from a []byte parameter to a recursive
// call's argument. Each drop recorded here is one such chain, cut. Resolved
// says how many callees VTA offers at the site — a drop with Resolved > 0 is
// one the existing call graph could already have carried.
type TaintDrop struct {
	In         string
	Pos        token.Position
	Kind       string // "interface invoke" or "func value"
	TaintedArg int    // how many arguments were tainted when the site was dropped
	Resolved   int    // callees VTA offers here
}

// CollectTaintDrops enables drop recording. Off by default: the bookkeeping sits
// in the innermost loop of a fixpoint that runs to convergence, so it is work
// done on every pass over every call site for a report almost no run asks for.
var CollectTaintDrops bool

// LastTaintDrops holds the drops seen by the most recent AnalyzeBufferRecursion
// call, and is populated only when CollectTaintDrops is set. Diagnostic only —
// nothing in the analysis reads it.
var LastTaintDrops []TaintDrop

// AnalyzeBufferRecursion finds recursive functions whose recursive-call argument is
// derived from input bytes.
//
// The taint is interprocedural over call arguments and field-sensitive but
// object-insensitive: a store of a tainted value into a field taints that field for
// every object of the type. That coarseness is deliberate — sfnt stages decoded
// glyph indices through a shared scratch buffer (b.compoundStack[i].glyphIndex),
// and a purely value-based taint loses the chain at exactly that point.
func AnalyzeBufferRecursion(cg *CG, fset *token.FileSet, inScopeFn func(*ssa.Function) bool) []BufferTraversal {
	type fieldKey struct {
		typ   string
		index int
	}

	funcs := make([]*ssa.Function, 0, len(cg.Graph.Nodes))
	for _, f := range cg.Funcs() {
		if f.Blocks != nil && inScopeFn(f) {
			funcs = append(funcs, f)
		}
	}

	tainted := make(map[ssa.Value]bool)
	fields := make(map[fieldKey]bool)

	// Diagnostic: dropped call sites that were carrying live taint. Keyed by
	// instruction so the fixpoint's repeated passes count each site once.
	drops := map[ssa.CallInstruction]*TaintDrop{}
	vtaCallees := func(f *ssa.Function, site ssa.CallInstruction) int {
		node := cg.Graph.Nodes[f]
		if node == nil {
			return 0
		}
		n := 0
		for _, e := range node.Out {
			if e.Site == site && e.Callee != nil {
				n++
			}
		}
		return n
	}

	// soleCallee recovers a callee for a dynamic site that VTA resolves to
	// exactly one target. Taint is a may-property, so a site with several
	// possible callees would need the union of their summaries; with one there
	// is nothing to join and the site behaves exactly like a static call. That
	// single case covers most of the dropped sites measured across our targets,
	// which is why it is worth doing on its own.
	soleCallee := func(f *ssa.Function, site ssa.CallInstruction) *ssa.Function {
		node := cg.Graph.Nodes[f]
		if node == nil {
			return nil
		}
		var only *ssa.Function
		for _, e := range node.Out {
			if e.Site != site || e.Callee == nil {
				continue
			}
			if only != nil && only != e.Callee.Func {
				return nil // more than one target: needs a join, not this shortcut
			}
			only = e.Callee.Func
		}
		if only != nil && only.Blocks == nil {
			return nil // no body: nothing to propagate into
		}
		return only
	}

	fieldOf := func(fa *ssa.FieldAddr) (fieldKey, bool) {
		ptr, ok := types.Unalias(fa.X.Type()).(*types.Pointer)
		if !ok {
			return fieldKey{}, false
		}
		return fieldKey{ptr.Elem().String(), fa.Field}, true
	}

	// Seed: every []byte parameter is attacker-controlled input.
	for _, f := range funcs {
		for _, p := range f.Params {
			if isByteSlice(p.Type()) {
				tainted[p] = true
			}
		}
	}

	for changed := true; changed; {
		changed = false
		for _, f := range funcs {
			for _, b := range f.Blocks {
				for _, instr := range b.Instrs {
					// Reading a tainted field yields tainted data.
					if v, ok := instr.(ssa.Value); ok && !tainted[v] {
						if load, ok := instr.(*ssa.UnOp); ok {
							if fa, ok := load.X.(*ssa.FieldAddr); ok {
								if k, ok := fieldOf(fa); ok && fields[k] {
									tainted[v] = true
									changed = true
									continue
								}
							}
						}
						// Offset arithmetic keeps a decoded index
						// attacker-controlled. The heap-flow taint ignores
						// BinOp because pointer derivation does not go through
						// arithmetic; for a buffer parser it is the whole point.
						if bin, ok := instr.(*ssa.BinOp); ok {
							if tainted[bin.X] || tainted[bin.Y] {
								tainted[v] = true
								changed = true
								continue
							}
						}
						if propagates(instr, tainted) {
							tainted[v] = true
							changed = true
						}
					}
					// Writing tainted data into a field taints that field.
					if st, ok := instr.(*ssa.Store); ok && tainted[st.Val] {
						if fa, ok := st.Addr.(*ssa.FieldAddr); ok {
							if k, ok := fieldOf(fa); ok && !fields[k] {
								fields[k] = true
								changed = true
							}
						}
					}
					// Passing tainted data taints the callee's parameter.
					if call, ok := instr.(ssa.CallInstruction); ok {
						callee := call.Common().StaticCallee()
						if callee == nil {
							callee = soleCallee(f, call)
						}
						if callee == nil || callee.Params == nil {
							// Record only real dropped calls carrying taint:
							// builtins have no callee to summarise, and a site
							// with no tainted argument costs nothing.
							if _, isBuiltin := call.Common().Value.(*ssa.Builtin); CollectTaintDrops && callee == nil && !isBuiltin {
								n := 0
								for _, arg := range call.Common().Args {
									if tainted[arg] {
										n++
									}
								}
								if n > 0 {
									kind := "func value"
									if call.Common().IsInvoke() {
										kind = "interface invoke"
									}
									if d, seen := drops[call]; seen {
										if n > d.TaintedArg {
											d.TaintedArg = n
										}
									} else {
										drops[call] = &TaintDrop{
											In:         f.String(),
											Pos:        fset.Position(call.Common().Pos()),
											Kind:       kind,
											TaintedArg: n,
											Resolved:   vtaCallees(f, call),
										}
									}
								}
							}
							continue
						}
						for i, arg := range call.Common().Args {
							if i < len(callee.Params) && tainted[arg] && !tainted[callee.Params[i]] {
								tainted[callee.Params[i]] = true
								changed = true
							}
						}
					}
				}
			}
		}
	}

	LastTaintDrops = nil
	for _, d := range drops {
		LastTaintDrops = append(LastTaintDrops, *d)
	}
	sort.Slice(LastTaintDrops, func(i, j int) bool {
		if LastTaintDrops[i].In != LastTaintDrops[j].In {
			return LastTaintDrops[i].In < LastTaintDrops[j].In
		}
		return LastTaintDrops[i].Pos.Offset < LastTaintDrops[j].Pos.Offset
	})

	// Report recursive functions whose recursive call carries tainted data.
	var out []BufferTraversal
	for _, f := range funcs {
		if !cg.IsRecursive(f) {
			continue
		}
		if cg.Graph.Nodes[f] == nil {
			continue
		}
		for _, e := range cg.OutEdges(f) {
			if e.Site == nil || e.Callee == nil || !cg.SameCycle(f, e.Callee.Func) {
				continue
			}
			for i, arg := range e.Site.Common().Args {
				if !tainted[arg] {
					continue
				}
				// A byte slice passed down is just the input being carried along;
				// a scalar decoded from it is an index the attacker chose, which
				// is what makes the DAG.
				via := "input-derived index"
				if isByteSlice(arg.Type()) {
					via = "input buffer"
				}
				out = append(out, BufferTraversal{
					Func: f, Via: via,
					Pos:   fset.Position(e.Site.Common().Pos()),
					Sites: resolutionSites(f, tainted, fset),
				})
				_ = i
				break
			}
			break
		}
	}
	sort.Slice(out, func(i, j int) bool { return out[i].Func.String() < out[j].Func.String() })
	return out
}

// MarkBufferTriggered flags the buffer traversals reachable from entries.
func MarkBufferTriggered(cg *CG, ts []BufferTraversal, entries []*ssa.Function) {
	reach := cg.ReachableFrom(entries)
	for i := range ts {
		ts[i].Triggered = reach[ts[i].Func]
	}
}

// resolutionSites finds where an input-derived index is used to index a table —
// the sharing mechanism, and the buffer-side analogue of the ALIASED evidence the
// composite path reports. Two components naming the same index resolve to the same
// bytes, which is exactly what turns the traversal tree into a DAG.
//
// The search follows static callees two levels down, because the decode and the
// lookup are usually in different functions: sfnt's loadGlyf hands its glyph index
// to viewGlyphData, which indexes the loca table with it.
func resolutionSites(f *ssa.Function, tainted map[ssa.Value]bool, fset *token.FileSet) []string {
	var out []string
	seen := map[*ssa.Function]bool{f: true}
	frontier := []*ssa.Function{f}

	for depth := 0; depth < 3 && len(frontier) > 0; depth++ {
		var next []*ssa.Function
		for _, g := range frontier {
			if g.Blocks == nil {
				continue
			}
			for _, b := range g.Blocks {
				for _, instr := range b.Instrs {
					var idx ssa.Value
					var kind string
					switch v := instr.(type) {
					case *ssa.IndexAddr:
						idx, kind = v.Index, "slice index"
					case *ssa.Index:
						idx, kind = v.Index, "array index"
					case *ssa.Lookup:
						idx, kind = v.Index, "map lookup"
					}
					if idx != nil && tainted[idx] {
						out = append(out, fmt.Sprintf("%s (%s) at %s",
							g.RelString(nil), kind, fset.Position(instr.Pos())))
						continue
					}
					if call, ok := instr.(ssa.CallInstruction); ok {
						if callee := call.Common().StaticCallee(); callee != nil && !seen[callee] {
							seen[callee] = true
							next = append(next, callee)
						}
					}
				}
			}
		}
		frontier = next
	}
	if len(out) > 4 {
		out = out[:4]
	}
	return out
}

func isByteSlice(t types.Type) bool {
	s, ok := types.Unalias(t).(*types.Slice)
	if !ok {
		return false
	}
	b, ok := types.Unalias(s.Elem()).(*types.Basic)
	return ok && b.Kind() == types.Byte
}
