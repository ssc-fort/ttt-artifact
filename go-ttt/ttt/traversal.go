package ttt

import (
	"go/token"
	"go/types"
	"sort"

	"golang.org/x/tools/go/ssa"
)

// Traversal is a recursive function that receives a composite and descends into a
// child reached through that composite (Definition 5). Confirmed records whether the
// heap-flow check found an actual path from a composite parameter to an argument of
// the recursive call, as opposed to merely a recursive function that happens to take
// a composite-typed parameter.
type Traversal struct {
	Func      *ssa.Function
	On        *types.Named // the composite type it traverses
	Confirmed bool
	Triggered bool // reachable from an entry point (Definition 6)
	Pos       token.Position
}

// DetectTraversals finds recursive functions operating on the given composite types.
func DetectTraversals(cg *CG, composites []Composite, fset *token.FileSet, inScopeFn func(*ssa.Function) bool) []Traversal {
	related := make(map[*types.Named]bool)
	for _, c := range composites {
		related[c.Cont] = true
		related[c.Comp] = true
		if c.Via != nil {
			related[c.Via] = true
		}
	}

	var out []Traversal
	for _, f := range cg.Funcs() {
		if !inScopeFn(f) || !cg.IsRecursive(f) {
			continue
		}
		on := compositeParam(f, related)
		if on == nil {
			continue
		}
		out = append(out, Traversal{
			Func:      f,
			On:        on,
			Confirmed: flowsToRecursiveCall(cg, f, related),
			Pos:       fset.Position(f.Pos()),
		})
	}

	sort.Slice(out, func(i, j int) bool { return out[i].Func.String() < out[j].Func.String() })
	return out
}

// MarkTriggered flags the traversals reachable from entries.
func MarkTriggered(cg *CG, ts []Traversal, entries []*ssa.Function) {
	reach := cg.ReachableFrom(entries)
	for i := range ts {
		ts[i].Triggered = reach[ts[i].Func]
	}
}

// compositeParam returns the composite type among f's parameters, receiver
// included. In SSA a method's receiver is simply Params[0].
func compositeParam(f *ssa.Function, related map[*types.Named]bool) *types.Named {
	for _, p := range f.Params {
		for _, n := range ComponentTypes(p.Type()) {
			if related[n] {
				return n
			}
		}
	}
	return nil
}

// flowsToRecursiveCall reports whether a value derived from a composite parameter —
// through field loads, index loads, map lookups, casts, or accessor calls — reaches
// an argument of a call that closes the recursion cycle. This is the SSA analogue of
// TraversalDetector.flowsToRecursiveCall in the Java implementation: intraprocedural
// and structural, an over-approximation of the paper's field-sensitive
// heap-access-path query.
func flowsToRecursiveCall(cg *CG, f *ssa.Function, related map[*types.Named]bool) bool {
	tainted := make(map[ssa.Value]bool)
	for _, p := range f.Params {
		for _, n := range ComponentTypes(p.Type()) {
			if related[n] {
				tainted[p] = true
				break
			}
		}
	}
	if len(tainted) == 0 {
		return false
	}

	// Fixpoint over all instructions; block order is irrelevant because we iterate
	// to saturation.
	for changed := true; changed; {
		changed = false
		for _, b := range f.Blocks {
			for _, instr := range b.Instrs {
				v, ok := instr.(ssa.Value)
				if !ok || tainted[v] {
					continue
				}
				if propagates(instr, tainted) {
					tainted[v] = true
					changed = true
				}
			}
		}
	}

	// A call edge that stays inside the recursion cycle, carrying a tainted value.
	node := cg.Graph.Nodes[f]
	if node == nil {
		return false
	}
	for _, e := range node.Out {
		if e.Site == nil || e.Callee == nil || e.Callee.Func == nil {
			continue
		}
		if !cg.SameCycle(f, e.Callee.Func) {
			continue
		}
		common := e.Site.Common()
		if common.Value != nil && tainted[common.Value] {
			return true
		}
		for _, a := range common.Args {
			if tainted[a] {
				return true
			}
		}
	}
	return false
}

// propagates reports whether instr derives its value from an already-tainted one.
func propagates(instr ssa.Instruction, tainted map[ssa.Value]bool) bool {
	switch v := instr.(type) {
	case *ssa.FieldAddr: // &x.f — the heap-access path
		return tainted[v.X]
	case *ssa.Field: // x.f on a value struct
		return tainted[v.X]
	case *ssa.IndexAddr: // &x[i]
		return tainted[v.X]
	case *ssa.Index: // x[i]
		return tainted[v.X]
	case *ssa.Lookup: // m[k] — alias/anchor resolution shows up here
		return tainted[v.X]
	case *ssa.UnOp: // *p, the load that follows a FieldAddr
		return tainted[v.X]
	case *ssa.Slice:
		return tainted[v.X]
	case *ssa.MakeInterface:
		return tainted[v.X]
	case *ssa.ChangeType:
		return tainted[v.X]
	case *ssa.ChangeInterface:
		return tainted[v.X]
	case *ssa.Convert:
		return tainted[v.X]
	case *ssa.TypeAssert:
		return tainted[v.X]
	case *ssa.Extract: // result of a multi-value call or comma-ok
		return tainted[v.Tuple]
	case *ssa.Next: // range over a tainted collection
		return tainted[v.Iter]
	case *ssa.Range:
		return tainted[v.X]
	case *ssa.Phi:
		for _, e := range v.Edges {
			if tainted[e] {
				return true
			}
		}
	case *ssa.Call:
		// Accessor calls: a getter on a tainted receiver yields a child. Mirrors
		// the collection-accessor rule of the Java version, and is the same
		// over-approximation.
		c := v.Common()
		if c.Value != nil && tainted[c.Value] {
			return true
		}
		for _, a := range c.Args {
			if tainted[a] {
				return true
			}
		}
	}
	return false
}
