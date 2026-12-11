package main

import (
	"fmt"
	"os"
	"sort"
	"text/tabwriter"

	"golang.org/x/tools/go/ssa"

	"github.com/ssc-fort/go-ttt/ttt"
)

// Report is the machine-readable form of the findings.
//
// The shared keys — target, analysisMillis, composites, traversals,
// triggeredTraversals, and the field names inside them — are exactly the ones the
// Java, PyCG and JS analysers emit, so a Go findings.json is readable by the same
// downstream tooling without a special case. The Go-specific detail (the aliasing
// verdict, buffer traversals, source positions) rides along in extra keys, which
// those consumers ignore.
type Report struct {
	Target         string          `json:"target"`
	AnalysisMillis int64           `json:"analysisMillis"`
	Composites     []CompositeJSON `json:"composites"`
	Traversals     []TraversalJSON `json:"traversals"`
	Triggered      []TriggeredJSON `json:"triggeredTraversals"`

	// Go-specific.
	Buffered []BufferJSON `json:"bufferTraversals"`
	Entries  int          `json:"entryPoints"`
}

type CompositeJSON struct {
	Container    string  `json:"container"`
	Component    string  `json:"component"`
	Intermediate *string `json:"intermediate"`
	Field        string  `json:"field"`
	Kind         string  `json:"kind"` // FIELD | ARRAY | COLLECTION | INDIRECT

	// Go-specific.
	Topology string   `json:"topology"` // SELF | IFACE | INDIRECT
	Edge     string   `json:"edge"`     // SLICE | MAP | ARRAY | PTR | FIELD | CHAN
	Aliasing string   `json:"aliasing"`
	Evidence []string `json:"evidence,omitempty"`
	Pos      string   `json:"pos"`
}

type TraversalJSON struct {
	Method        string `json:"method"`
	ComponentType string `json:"componentType"`
	FlowConfirmed bool   `json:"flowConfirmed"`

	// Go-specific.
	Triggered bool   `json:"triggered"`
	Pos       string `json:"pos"`
}

// TriggeredJSON is a traversal an entry point can actually reach (Definition 6),
// with the shortest path that reaches it. Kind is the Go-specific part: a buffer
// traversal is a trigger just as much as a heap one, and on a Go target it is
// often the only kind there is, so it belongs in this list rather than only in
// bufferTraversals where nothing downstream would look for it.
type TriggeredJSON struct {
	Method         string `json:"method"`
	EntryPoint     string `json:"entryPoint"`
	CallPathLength int    `json:"callPathLength"`
	Kind           string `json:"kind"` // heap | buffer
}

// BufferJSON is a recursion whose DAG lives in the input rather than the heap.
type BufferJSON struct {
	Func      string   `json:"func"`
	Via       string   `json:"via"`
	Sites     []string `json:"resolutionSites,omitempty"`
	Triggered bool     `json:"triggered"`
	Pos       string   `json:"pos"`
}

// associationKind translates a Go topology into the vocabulary the Java analyser
// uses for the shared `kind` key, so the same word means the same shape when the
// ecosystems are compared. The Go-native distinction survives in `topology`/`edge`.
func associationKind(c ttt.Composite) string {
	if c.Kind == "INDIRECT" {
		return "INDIRECT"
	}
	switch c.Container {
	case "SLICE", "MAP", "CHAN":
		return "COLLECTION"
	case "ARRAY":
		return "ARRAY"
	default: // PTR, FIELD
		return "FIELD"
	}
}

func buildReport(target string, cg *ttt.CG, composites []ttt.Composite, aliases []ttt.Alias,
	traversals []ttt.Traversal, bufs []ttt.BufferTraversal, entries []*ssa.Function,
	fanOnly, all bool, millis int64) Report {

	// Empty, not nil: the shared schema says these keys hold arrays, and a
	// consumer that iterates them must not have to special-case JSON null.
	rep := Report{
		Target: target, AnalysisMillis: millis, Entries: len(entries),
		Composites: []CompositeJSON{}, Traversals: []TraversalJSON{},
		Triggered: []TriggeredJSON{}, Buffered: []BufferJSON{},
	}

	for _, a := range aliases {
		c := a.Composite
		if fanOnly && !ttt.FanOut(c.Container) {
			continue
		}
		if !all && (a.Verdict == ttt.AliasFreshOnly || a.Verdict == ttt.AliasNone) {
			continue
		}
		cj := CompositeJSON{
			Container: c.Cont.String(),
			Component: c.Comp.String(),
			Field:     c.Field.Name(),
			Kind:      associationKind(c),
			Topology:  c.Kind,
			Edge:      c.Container,
			Aliasing:  a.Verdict,
			Pos:       c.Pos.String(),
		}
		if c.Via != nil {
			via := c.Via.String()
			cj.Intermediate = &via
		}
		for i, s := range a.Sites {
			if i >= 3 || s.Class == "FRESH" {
				break
			}
			cj.Evidence = append(cj.Evidence,
				fmt.Sprintf("%s: %s (%s) at %s", s.Class, s.Func.String(), s.Why, s.Pos))
		}
		rep.Composites = append(rep.Composites, cj)
	}

	for _, t := range traversals {
		rep.Traversals = append(rep.Traversals, TraversalJSON{
			Method:        t.Func.String(),
			ComponentType: t.On.String(),
			FlowConfirmed: t.Confirmed,
			Triggered:     t.Triggered,
			Pos:           t.Pos.String(),
		})
		if t.Triggered {
			rep.Triggered = append(rep.Triggered, triggered(cg, entries, t.Func, "heap"))
		}
	}

	for _, b := range bufs {
		rep.Buffered = append(rep.Buffered, BufferJSON{
			Func: b.Func.String(), Via: b.Via, Sites: b.Sites, Triggered: b.Triggered, Pos: b.Pos.String(),
		})
		if b.Triggered {
			rep.Triggered = append(rep.Triggered, triggered(cg, entries, b.Func, "buffer"))
		}
	}

	// Most interesting first: confirmed heap flow and reachable from an entry point.
	sort.SliceStable(rep.Traversals, func(i, j int) bool {
		si := btoi(rep.Traversals[i].FlowConfirmed) + btoi(rep.Traversals[i].Triggered)
		sj := btoi(rep.Traversals[j].FlowConfirmed) + btoi(rep.Traversals[j].Triggered)
		return si > sj
	})
	return rep
}

// triggered names the shortest path an entry point takes to reach f. MarkTriggered
// has already established that one exists, so an empty path here means only that
// the path search and the reachability set disagree; report the length as 0 rather
// than inventing an entry point.
func triggered(cg *ttt.CG, entries []*ssa.Function, f *ssa.Function, kind string) TriggeredJSON {
	t := TriggeredJSON{Method: f.String(), Kind: kind}
	if path := cg.PathFrom(entries, f); len(path) > 0 {
		t.EntryPoint = path[0].String()
		t.CallPathLength = len(path)
	}
	return t
}

func btoi(b bool) int {
	if b {
		return 1
	}
	return 0
}

func printReport(r Report) {
	w := tabwriter.NewWriter(os.Stdout, 0, 4, 2, ' ', 0)

	fmt.Printf("go-ttt — %s  (%d entry points, %d ms)\n\n", r.Target, r.Entries, r.AnalysisMillis)

	fmt.Println("TOPOLOGY — composites with a shareable child edge")
	fmt.Fprintln(w, "  CONTAINER\tFIELD\tCOMPONENT\tKIND\tEDGE\tALIASING")
	for _, c := range r.Composites {
		via := ""
		if c.Intermediate != nil {
			via = " via " + short(*c.Intermediate)
		}
		fmt.Fprintf(w, "  %s\t%s\t%s\t%s\t%s\t%s\n",
			short(c.Container), c.Field, short(c.Component)+via, c.Topology, c.Edge, c.Aliasing)
	}
	w.Flush()
	if len(r.Composites) == 0 {
		fmt.Println("  (none)")
	}

	fmt.Println("\n  evidence for aliasable edges:")
	for _, c := range r.Composites {
		for _, e := range c.Evidence {
			fmt.Printf("    %s.%s  %s\n", short(c.Container), c.Field, e)
		}
	}

	fmt.Println("\nTRAVERSAL / TRIGGER — recursive functions over those types")
	fmt.Fprintln(w, "  FUNCTION\tON\tHEAP-FLOW\tTRIGGERED")
	for _, t := range r.Traversals {
		fmt.Fprintf(w, "  %s\t%s\t%s\t%s\n",
			t.Method, short(t.ComponentType), yesno(t.FlowConfirmed), yesno(t.Triggered))
	}
	w.Flush()
	if len(r.Traversals) == 0 {
		fmt.Println("  (none)")
	}

	fmt.Println("\nBUFFER TRAVERSAL — recursion driven by the input, not the heap")
	fmt.Fprintln(w, "  FUNCTION\tVIA\tTRIGGERED\tSITE")
	for _, b := range r.Buffered {
		fmt.Fprintf(w, "  %s\t%s\t%s\t%s\n", b.Func, b.Via, yesno(b.Triggered), b.Pos)
	}
	w.Flush()
	if len(r.Buffered) == 0 {
		fmt.Println("  (none)")
	}
	// Mutually recursive traversals share callees, so the same lookup is reached
	// from each of them; report each distinct site once.
	shown := map[string]bool{}
	for _, b := range r.Buffered {
		for _, s := range b.Sites {
			if !shown[s] {
				shown[s] = true
				fmt.Printf("    resolves via %s\n", s)
			}
		}
	}
}

func yesno(b bool) string {
	if b {
		return "yes"
	}
	return "no"
}

// short trims the package path down to its last element for readability.
func short(s string) string {
	i := len(s) - 1
	for i >= 0 && s[i] != '/' {
		i--
	}
	return s[i+1:]
}
