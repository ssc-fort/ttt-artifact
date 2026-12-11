// Package ttt implements the "three T's" analysis — Topology, Traversal, Trigger —
// for Go, following Rasheed, Dietrich and Tahir, "Caught in the Web: DoS
// Vulnerabilities in Parsers for Structured Data" (ESORICS 2021).
//
// The Java implementation in this repository detects a composite topology through
// the class hierarchy (a container class that is a subtype of the component type it
// holds). Go has no inheritance, so the topology takes three distinct shapes here —
// see [Composite] — and one of them, the directly recursive struct, is so common in
// Go that topology alone is not a useful signal. The discriminator this
// implementation adds is [Aliasing]: whether the child edge can ever be written with
// a value that is not a fresh allocation. Only then can a small input build a
// many-to-many object graph rather than a tree.
package ttt

import (
	"go/types"
)

// ComponentTypes returns the named types an association edge from a field of this
// type can target: the field's own named type, and the element/key types reached
// through pointers, slices, arrays, maps, channels, and generic type arguments.
//
// This is the Go analogue of Types.componentClasses in the Java implementation, but
// exact rather than best-effort: Go keeps element types in the type system, so there
// is no erasure to undo by parsing generic signature strings out of the bytecode.
func ComponentTypes(t types.Type) []*types.Named {
	var out []*types.Named
	seen := make(map[types.Type]bool)

	var walk func(types.Type)
	walk = func(t types.Type) {
		if t == nil || seen[t] {
			return
		}
		seen[t] = true

		switch u := types.Unalias(t).(type) {
		case *types.Named:
			out = append(out, u)
			// A named container (type Nodes []*Node) is an association edge to its
			// element type as much as an anonymous one is.
			switch u.Underlying().(type) {
			case *types.Slice, *types.Array, *types.Map, *types.Chan, *types.Pointer:
				walk(u.Underlying())
			}
			if ta := u.TypeArgs(); ta != nil {
				for i := 0; i < ta.Len(); i++ {
					walk(ta.At(i))
				}
			}
		case *types.Pointer:
			walk(u.Elem())
		case *types.Slice:
			walk(u.Elem())
		case *types.Array:
			walk(u.Elem())
		case *types.Chan:
			walk(u.Elem())
		case *types.Map:
			walk(u.Key())
			walk(u.Elem())
		}
	}
	walk(t)
	return out
}

// IsSubtype reports whether a value of container type cont can stand in for the
// component type comp — the Go replacement for the Esubtype edge of Definition 1.
//
// Three shapes qualify, and they are not equally interesting:
//
//   - identity (cont == comp): the directly recursive struct, type Node struct
//     { Kids []*Node }. Ubiquitous in Go parsers, so near-worthless on its own.
//   - interface satisfaction: cont, or *cont, implements the interface comp. This
//     is the true analogue of the paper's composite, and it also subsumes struct
//     embedding, since an embedded field promotes its methods to the outer type.
//
// The empty interface is excluded for the same reason the Java version excludes
// java.lang.Object: everything satisfies it, so it matches trivially.
func IsSubtype(cont, comp *types.Named) bool {
	if cont == nil || comp == nil {
		return false
	}
	if types.Identical(cont, comp) {
		return true
	}
	iface, ok := comp.Underlying().(*types.Interface)
	if !ok {
		return false
	}
	if iface.Empty() {
		return false
	}
	return types.Implements(cont, iface) ||
		types.Implements(types.NewPointer(cont), iface)
}

// ContainerKind names the outermost container an association edge passes through.
// A composite whose edge is a slice or map can hold many children per parent, which
// is what makes fan-out — and therefore exponential blow-up — possible at all; a
// plain pointer field can only ever build a chain.
func ContainerKind(t types.Type) string {
	switch u := types.Unalias(t).(type) {
	case *types.Named:
		switch u.Underlying().(type) {
		case *types.Slice, *types.Array, *types.Map, *types.Chan, *types.Pointer:
			return ContainerKind(u.Underlying())
		}
		return "FIELD"
	case *types.Pointer:
		if k := ContainerKind(u.Elem()); k != "FIELD" {
			return k
		}
		return "PTR"
	case *types.Slice:
		return "SLICE"
	case *types.Array:
		return "ARRAY"
	case *types.Map:
		return "MAP"
	case *types.Chan:
		return "CHAN"
	}
	return "FIELD"
}

// FanOut reports whether the container kind admits more than one child per parent.
// Without fan-out the object graph is a chain, and the traversal is linear however
// much sharing there is.
func FanOut(kind string) bool {
	switch kind {
	case "SLICE", "ARRAY", "MAP", "CHAN":
		return true
	}
	return false
}

// structOf returns the struct underlying a named type, if it has one.
func structOf(n *types.Named) *types.Struct {
	s, _ := n.Underlying().(*types.Struct)
	return s
}
