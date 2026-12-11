// Package fixtures contains self-contained mini-models used to calibrate the
// analysis, mirroring samples/fixtures in the Java implementation. Two are positive
// controls with a genuine many-to-many topology; the third is a negative control
// that has the same recursive shape but can only ever build a tree.
//
// Run the analyser over this package and check the verdicts:
//
//	go-ttt -pkgs github.com/ssc-fort/go-ttt/fixtures -all
package fixtures

// --- Positive control 1: interface-mediated composite with an alias table. ---
// Models a YAML document with anchors, or a PDF with indirect object references.
// The child written into Kids comes out of the anchors map, so two parents can be
// given the same child and the graph becomes a DAG.

type Node interface{ isNode() }

type Scalar struct{ Val string }

func (*Scalar) isNode() {}

type Mapping struct {
	Kids []Node
}

func (*Mapping) isNode() {}

type Doc struct {
	anchors map[string]Node
}

func (d *Doc) Parse(names []string) *Mapping {
	m := &Mapping{}
	for _, n := range names {
		if prev, ok := d.anchors[n]; ok {
			m.Kids = append(m.Kids, prev) // ALIASED: shared child
			continue
		}
		s := &Scalar{Val: n}
		d.anchors[n] = s
		m.Kids = append(m.Kids, s)
	}
	return m
}

// Walk is the traversal: recursive, receives the composite, descends into a child
// reached through it. Cost is exponential in nesting depth once Kids are shared.
func Walk(n Node) int {
	switch t := n.(type) {
	case *Mapping:
		total := 1
		for _, k := range t.Kids {
			total += Walk(k)
		}
		return total
	default:
		return 1
	}
}

// --- Positive control 2: directly recursive struct, still aliasable. ---
// Models a font's composite glyphs or a spreadsheet's formula references: children
// are looked up by index from a table of already-parsed entries.

type Glyph struct {
	Parts []*Glyph
}

type Font struct {
	glyphs map[int]*Glyph
}

func (f *Font) Load(id int, refs []int) *Glyph {
	g := &Glyph{}
	for _, r := range refs {
		g.Parts = append(g.Parts, f.glyphs[r]) // ALIASED: shared subglyph
	}
	f.glyphs[id] = g
	return g
}

func (g *Glyph) Count() int {
	n := 1
	for _, p := range g.Parts {
		n += p.Count()
	}
	return n
}

// --- Negative control: same recursive shape, fresh allocation only. ---
// A parser that builds one node per input token. Deeply nestable, so it can still
// exhaust the stack, but the object graph is a tree and its size is linear in the
// input — no exponential blow-up is reachable.

type Tree struct {
	Kids []*Tree
}

func Build(depth int) *Tree {
	t := &Tree{}
	if depth > 0 {
		t.Kids = append(t.Kids, Build(depth-1)) // FRESH
	}
	return t
}

func (t *Tree) Size() int {
	n := 1
	for _, k := range t.Kids {
		n += k.Size()
	}
	return n
}
