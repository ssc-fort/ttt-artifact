package ttt

import (
	"go/token"
	"go/types"
	"sort"

	"golang.org/x/tools/go/ssa"
)

// Aliasing verdicts for a composite's child edge.
const (
	AliasNone      = "NO-WRITES"  // no write site found in the analysed packages
	AliasFreshOnly = "FRESH-ONLY" // every child written is a freshly allocated object
	AliasUnknown   = "UNKNOWN"    // children come from calls we did not look through
	AliasCapable   = "ALIASABLE"  // some child is a value loaded from elsewhere
)

// Alias records whether a composite's child edge can ever hold a value that is not
// a fresh allocation.
//
// This predicate has no counterpart in the Java analysis, and it is what makes the
// analysis useful in Go. The paper's Topology relies on inheritance, which in Java
// is a strong signal; in Go the equivalent shape includes the directly recursive
// struct (type Node struct { Kids []*Node }), which nearly every parser has. A
// parser that allocates a fresh node per input token can only ever build a tree,
// whose size is linear in the input — deep recursion, but no exponential blow-up.
// The many-to-many object graph the attack needs requires sharing, and sharing
// requires that a child pointer be written from something other than a fresh
// allocation: a table lookup (YAML anchors, PDF indirect objects, JSON $ref, font
// glyph indices), a parameter, or a global.
type Alias struct {
	Composite Composite
	Verdict   string
	Sites     []AliasSite
}

// AliasSite is one write to a composite's child edge.
type AliasSite struct {
	Func  *ssa.Function
	Class string // FRESH | ALIASED | UNKNOWN
	Why   string // the SSA value kind that decided it
	Pos   token.Position
}

// AnalyzeAliasing classifies every write to each composite's child edge.
func AnalyzeAliasing(cg *CG, composites []Composite, fset *token.FileSet) []Alias {
	out := make([]Alias, len(composites))
	for i, c := range composites {
		out[i] = Alias{Composite: c, Verdict: AliasNone}
	}
	a := &aliasAnalysis{fresh: make(map[*ssa.Function]bool)}

	for _, f := range cg.Funcs() {
		if f.Blocks == nil {
			continue
		}
		for _, b := range f.Blocks {
			for _, instr := range b.Instrs {
				for i := range out {
					for _, val := range writesTo(instr, out[i].Composite) {
						class, why := a.classify(val, make(map[ssa.Value]bool))
						out[i].Sites = append(out[i].Sites, AliasSite{
							Func: f, Class: class, Why: why,
							Pos: fset.Position(instr.Pos()),
						})
					}
				}
			}
		}
	}

	for i := range out {
		out[i].Verdict = verdict(out[i].Sites)
		sort.SliceStable(out[i].Sites, func(a, b int) bool {
			sa, sb := out[i].Sites[a], out[i].Sites[b]
			if ra, rb := rank(sa.Class), rank(sb.Class); ra != rb {
				return ra < rb
			}
			if sa.Func.String() != sb.Func.String() {
				return sa.Func.String() < sb.Func.String()
			}
			return sa.Pos.Offset < sb.Pos.Offset
		})
	}
	return out
}

func rank(class string) int {
	switch class {
	case "ALIASED":
		return 0
	case "UNKNOWN":
		return 1
	}
	return 2
}

func verdict(sites []AliasSite) string {
	if len(sites) == 0 {
		return AliasNone
	}
	seenUnknown := false
	for _, s := range sites {
		switch s.Class {
		case "ALIASED":
			return AliasCapable
		case "UNKNOWN":
			seenUnknown = true
		}
	}
	if seenUnknown {
		return AliasUnknown
	}
	return AliasFreshOnly
}

// writesTo returns the child values an instruction stores into c's association
// field. It understands the three ways Go writes a child: a direct store to
// &parent.field, an append to a slice field, and a map update on a map field.
func writesTo(instr ssa.Instruction, c Composite) []ssa.Value {
	switch v := instr.(type) {
	case *ssa.Store:
		fa, ok := v.Addr.(*ssa.FieldAddr)
		if !ok || !matchesField(fa, c) {
			return nil
		}
		// parent.Kids = append(parent.Kids, child) — the children are the append
		// arguments, not the slice value being stored back. SSA packs a variadic
		// call's arguments into a fresh backing array, so those have to be
		// unpacked or every appended child looks like a fresh allocation.
		if call, ok := v.Val.(*ssa.Call); ok {
			if b, ok := call.Common().Value.(*ssa.Builtin); ok && b.Name() == "append" {
				var kids []ssa.Value
				for _, arg := range call.Common().Args[1:] {
					kids = append(kids, unpackVariadic(arg)...)
				}
				return kids
			}
		}
		return []ssa.Value{v.Val}

	case *ssa.MapUpdate:
		// parent.Kids[k] = child, where the map was loaded out of the field.
		if fa := originField(v.Map); fa != nil && matchesField(fa, c) {
			return []ssa.Value{v.Value}
		}
	}
	return nil
}

// matchesField reports whether a FieldAddr addresses c's association field.
func matchesField(fa *ssa.FieldAddr, c Composite) bool {
	ptr, ok := types.Unalias(fa.X.Type()).(*types.Pointer)
	if !ok {
		return false
	}
	named, ok := types.Unalias(ptr.Elem()).(*types.Named)
	if !ok {
		return false
	}
	return fa.Field == c.Index && types.Identical(named, c.Cont)
}

// unpackVariadic recovers the individual arguments of a variadic call. SSA lowers
// f(a, b) with a variadic tail into
//
//	t0 = new [2]T (varargs); t1 = &t0[0]; *t1 = a; t2 = &t0[1]; *t2 = b
//	t3 = slice t0[:];        f(..., t3...)
//
// so the interesting values are the ones stored into t0, not t0 itself.
func unpackVariadic(v ssa.Value) []ssa.Value {
	sl, ok := v.(*ssa.Slice)
	if !ok {
		return []ssa.Value{v}
	}
	alloc, ok := sl.X.(*ssa.Alloc)
	if !ok || alloc.Referrers() == nil {
		return []ssa.Value{v}
	}
	var out []ssa.Value
	for _, ref := range *alloc.Referrers() {
		idx, ok := ref.(*ssa.IndexAddr)
		if !ok || idx.Referrers() == nil {
			continue
		}
		for _, r := range *idx.Referrers() {
			if st, ok := r.(*ssa.Store); ok && st.Addr == idx {
				out = append(out, st.Val)
			}
		}
	}
	if len(out) == 0 {
		return []ssa.Value{v}
	}
	return out
}

// originField walks back from a loaded value to the FieldAddr it came from.
func originField(v ssa.Value) *ssa.FieldAddr {
	for i := 0; i < 8; i++ {
		switch x := v.(type) {
		case *ssa.FieldAddr:
			return x
		case *ssa.UnOp:
			v = x.X
		case *ssa.ChangeType:
			v = x.X
		default:
			return nil
		}
	}
	return nil
}

// aliasAnalysis carries the memo table for the interprocedural "always returns a
// freshly allocated object" summary.
type aliasAnalysis struct {
	fresh map[*ssa.Function]bool // memo; absent means not yet computed
	busy  map[*ssa.Function]bool
}

// returnsFresh reports whether every value f returns is freshly allocated. Without
// this, a recursive tree builder — t.Kids = append(t.Kids, Build(d-1)) — scores
// UNKNOWN and is indistinguishable from a lookup, which would defeat the whole
// point of the filter. Recursion is resolved optimistically (a greatest fixpoint):
// a call cycle that only ever allocates stays fresh.
func (a *aliasAnalysis) returnsFresh(f *ssa.Function) bool {
	if f == nil || f.Blocks == nil {
		return false // no body: cannot prove freshness
	}
	if v, ok := a.fresh[f]; ok {
		return v
	}
	if a.busy == nil {
		a.busy = make(map[*ssa.Function]bool)
	}
	if a.busy[f] {
		return true // in progress: assume fresh, confirm or refute on unwind
	}
	a.busy[f] = true
	defer delete(a.busy, f)

	result := true
	for _, b := range f.Blocks {
		ret, ok := b.Instrs[len(b.Instrs)-1].(*ssa.Return)
		if !ok {
			continue
		}
		for _, r := range ret.Results {
			// Only pointer-ish results can carry sharing; ignore the rest
			// (error values, counts, booleans).
			switch types.Unalias(r.Type()).(type) {
			case *types.Pointer, *types.Slice, *types.Map, *types.Interface, *types.Named:
			default:
				continue
			}
			if c, _ := a.classify(r, make(map[ssa.Value]bool)); c != "FRESH" {
				result = false
			}
		}
	}
	a.fresh[f] = result
	return result
}

// classify decides whether a stored child is a fresh allocation or a value that
// already existed — the latter being what allows two parents to share one child.
func (a *aliasAnalysis) classify(v ssa.Value, seen map[ssa.Value]bool) (string, string) {
	if v == nil || seen[v] {
		return "UNKNOWN", "cycle"
	}
	seen[v] = true

	switch x := v.(type) {
	// Freshly created: this edge cannot introduce sharing on its own.
	case *ssa.Alloc:
		return "FRESH", "alloc"
	case *ssa.MakeSlice:
		return "FRESH", "makeslice"
	case *ssa.MakeMap:
		return "FRESH", "makemap"
	case *ssa.MakeClosure:
		return "FRESH", "closure"
	case *ssa.Const:
		return "FRESH", "const"

	// Loaded from somewhere that already holds objects: sharing is possible.
	case *ssa.Lookup:
		return "ALIASED", "map lookup" // anchor / $ref / object-id resolution
	case *ssa.Index:
		return "ALIASED", "index load"
	case *ssa.IndexAddr:
		return "ALIASED", "index addr"
	case *ssa.Field:
		return "ALIASED", "field load"
	case *ssa.FieldAddr:
		return "ALIASED", "field addr"
	case *ssa.Global:
		return "ALIASED", "global"
	case *ssa.Parameter:
		return "ALIASED", "parameter"
	case *ssa.FreeVar:
		return "ALIASED", "captured var"
	case *ssa.UnOp:
		if x.X != nil {
			if c, why := a.classify(x.X, seen); c == "FRESH" {
				// *p where p is a fresh Alloc is still fresh.
				return c, why
			}
		}
		return "ALIASED", "load"

	// Transparent: look through.
	case *ssa.MakeInterface:
		return a.classify(x.X, seen)
	case *ssa.ChangeType:
		return a.classify(x.X, seen)
	case *ssa.ChangeInterface:
		return a.classify(x.X, seen)
	case *ssa.Convert:
		return a.classify(x.X, seen)
	case *ssa.Slice:
		return a.classify(x.X, seen)
	case *ssa.TypeAssert:
		return a.classify(x.X, seen)
	case *ssa.Extract:
		return a.classify(x.Tuple, seen)

	case *ssa.Phi:
		// Conservative: if any incoming edge can be a pre-existing object, the
		// merge can be too.
		worst, why := "FRESH", "phi"
		for _, e := range x.Edges {
			c, w := a.classify(e, seen)
			if rank(c) < rank(worst) {
				worst, why = c, "phi/"+w
			}
		}
		return worst, why

	case *ssa.Call:
		// A constructor that only ever allocates keeps the graph a tree; a
		// function that hands back something it looked up does not.
		if callee := x.Common().StaticCallee(); callee != nil {
			if a.returnsFresh(callee) {
				return "FRESH", "call returns fresh"
			}
			return "ALIASED", "call returns non-fresh"
		}
		return "UNKNOWN", "dynamic call result"
	}
	return "UNKNOWN", "other"
}
