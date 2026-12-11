package ttt

import (
	"go/token"
	"go/types"
	"sort"

	"golang.org/x/tools/go/packages"
)

// Composite is a detected topology (Definition 4): a container type Cont holding an
// association to a component type Comp such that Cont can stand in for Comp. That
// self-reference is what lets an object graph be many-to-many.
type Composite struct {
	Cont  *types.Named // the container type
	Comp  *types.Named // the component type it holds
	Field *types.Var   // the field carrying the association
	Index int          // Field's index in Cont's underlying struct
	Via   *types.Named // intermediate holder type for INDIRECT, else nil

	Kind      string // SELF | IFACE | INDIRECT
	Container string // SLICE | MAP | ARRAY | PTR | FIELD | CHAN
	Pos       token.Position
}

// Key identifies a composite by the field it hangs off, for deduplication.
func (c Composite) Key() string {
	return c.Cont.String() + "." + c.Field.Name() + "->" + c.Comp.String()
}

// DetectComposites finds every composite topology among the package-level named
// types of pkgs. inScope filters which types count as containers, keeping results
// focused on the library under analysis rather than its dependencies.
func DetectComposites(pkgs []*packages.Package, fset *token.FileSet, inScope func(*types.Named) bool) []Composite {
	var out []Composite
	seen := make(map[string]bool)

	for _, n := range namedTypes(pkgs) {
		if !inScope(n) {
			continue
		}
		st := structOf(n)
		if st == nil {
			continue
		}
		for i := 0; i < st.NumFields(); i++ {
			f := st.Field(i)
			kind := ContainerKind(f.Type())

			for _, comp := range ComponentTypes(f.Type()) {
				if types.Identical(comp, n) && kind == "FIELD" {
					// A struct cannot contain itself by value; this would be a
					// compile error, so it can only be a stale/odd type. Skip.
					continue
				}
				c := Composite{
					Cont: n, Comp: comp, Field: f, Index: i,
					Container: kind, Pos: fset.Position(f.Pos()),
				}
				switch {
				case types.Identical(comp, n):
					c.Kind = "SELF"
				case IsSubtype(n, comp):
					c.Kind = "IFACE"
				default:
					// One-hop indirect: the field holds a holder type whose own
					// fields reach a component that Cont satisfies. This is the
					// shape SnakeYAML's NodeTuple has in the Java analysis.
					if via, comp2 := indirect(n, comp); via != nil {
						c.Kind, c.Via, c.Comp = "INDIRECT", via, comp2
					} else {
						continue
					}
				}
				if !seen[c.Key()] {
					seen[c.Key()] = true
					out = append(out, c)
				}
			}
		}
	}

	sort.Slice(out, func(i, j int) bool {
		if out[i].Cont.String() != out[j].Cont.String() {
			return out[i].Cont.String() < out[j].Cont.String()
		}
		return out[i].Field.Name() < out[j].Field.Name()
	})
	return out
}

// indirect looks for a one-hop association: mid holds a component that cont
// satisfies. Returns the intermediate type and that component.
func indirect(cont, mid *types.Named) (*types.Named, *types.Named) {
	st := structOf(mid)
	if st == nil || types.Identical(cont, mid) {
		return nil, nil
	}
	for i := 0; i < st.NumFields(); i++ {
		for _, comp2 := range ComponentTypes(st.Field(i).Type()) {
			if IsSubtype(cont, comp2) {
				return mid, comp2
			}
		}
	}
	return nil, nil
}

// namedTypes collects the package-level named types of pkgs, deduplicated.
func namedTypes(pkgs []*packages.Package) []*types.Named {
	var out []*types.Named
	seen := make(map[*types.Named]bool)
	for _, p := range pkgs {
		if p.Types == nil {
			continue
		}
		scope := p.Types.Scope()
		for _, name := range scope.Names() {
			tn, ok := scope.Lookup(name).(*types.TypeName)
			if !ok {
				continue
			}
			n, ok := types.Unalias(tn.Type()).(*types.Named)
			if !ok || seen[n] {
				continue
			}
			seen[n] = true
			out = append(out, n)
		}
	}
	return out
}
