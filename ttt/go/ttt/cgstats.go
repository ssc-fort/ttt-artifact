package ttt

import (
	"fmt"
	"strings"

	"golang.org/x/tools/go/ssa"
)

// CGStats answers the question that decides whether resolving dynamic calls
// through VTA is worth doing in alias.go and buffer.go.
//
// Both files summarise callees with Common().StaticCallee(), which is nil for
// interface dispatch, so those sites fall back to UNKNOWN (alias) or stop
// propagating (buffer). Replacing that with the VTA edges only pays off where
// the resolved callee set is SMALL: freshness is a must-property joined by
// conjunction, so one weak member in a large set sinks the site back to
// ALIASED and the verdict does not move.
//
// This is a whole-call-graph approximation, not a per-pass count — it walks
// every in-scope function the call graph knows about rather than only the
// values the two passes actually classify. The ratio is what the decision
// turns on, not the absolute.
type CGStats struct {
	Funcs       int
	Calls       int // real calls in scope (builtins excluded)
	Builtin     int // len/append/panic/... — nil StaticCallee, but nothing to summarise
	Static      int // StaticCallee() != nil
	Dynamic     int // StaticCallee() == nil and not a builtin
	Invoke      int // subset of Dynamic: interface method calls
	FuncValue   int // subset of Dynamic: calls through a func value
	Buckets     map[string]int
	SmallSets   int // dynamic sites VTA resolves to 1-3 callees
	WithBodies  int // dynamic sites where every resolved callee has a body
	MaxSetSize  int
	TotalEdges  int
}

// CollectCGStats counts static vs dynamic call sites and, for the dynamic
// ones, how many callees VTA resolves at that site.
func CollectCGStats(cg *CG, inScopeFn func(*ssa.Function) bool) *CGStats {
	s := &CGStats{Buckets: map[string]int{}}

	for f, node := range cg.Graph.Nodes {
		if f == nil || f.Blocks == nil || !inScopeFn(f) {
			continue
		}
		s.Funcs++

		// VTA edges for this function, indexed by call site.
		bySite := map[ssa.CallInstruction][]*ssa.Function{}
		if node != nil {
			for _, e := range node.Out {
				if e.Site == nil || e.Callee == nil {
					continue
				}
				bySite[e.Site] = append(bySite[e.Site], e.Callee.Func)
			}
		}

		for _, b := range f.Blocks {
			for _, instr := range b.Instrs {
				call, ok := instr.(ssa.CallInstruction)
				if !ok {
					continue
				}
				// StaticCallee() is nil for builtins too (len, append, panic).
				// Those are not calls the passes could ever summarise, so
				// counting them as dynamic would badly overstate the gap.
				if _, isBuiltin := call.Common().Value.(*ssa.Builtin); isBuiltin {
					s.Builtin++
					continue
				}
				s.Calls++
				if call.Common().StaticCallee() != nil {
					s.Static++
					continue
				}
				s.Dynamic++
				if call.Common().IsInvoke() {
					s.Invoke++
				} else {
					s.FuncValue++
				}

				callees := bySite[call]
				n := len(callees)
				s.TotalEdges += n
				if n > s.MaxSetSize {
					s.MaxSetSize = n
				}
				if n >= 1 && n <= 3 {
					s.SmallSets++
				}
				if n > 0 {
					allBodies := true
					for _, c := range callees {
						if c == nil || c.Blocks == nil {
							allBodies = false
							break
						}
					}
					if allBodies {
						s.WithBodies++
					}
				}
				s.Buckets[bucket(n)]++
			}
		}
	}
	return s
}

func bucket(n int) string {
	switch {
	case n == 0:
		return "0 (unresolved)"
	case n == 1:
		return "1"
	case n <= 3:
		return "2-3"
	case n <= 10:
		return "4-10"
	}
	return ">10"
}

func (s *CGStats) String() string {
	var b strings.Builder
	pct := func(n int) string {
		if s.Calls == 0 {
			return "  0.0%"
		}
		return fmt.Sprintf("%5.1f%%", 100*float64(n)/float64(s.Calls))
	}
	fmt.Fprintf(&b, "CALL-GRAPH STATS (%d in-scope functions with bodies)\n", s.Funcs)
	fmt.Fprintf(&b, "  call sites          %6d   (+%d builtin, excluded)\n", s.Calls, s.Builtin)
	fmt.Fprintf(&b, "  static callee       %6d  %s   <- the passes handle these\n", s.Static, pct(s.Static))
	fmt.Fprintf(&b, "  dynamic             %6d  %s   <- currently UNKNOWN / not propagated\n", s.Dynamic, pct(s.Dynamic))
	fmt.Fprintf(&b, "    interface invoke  %6d\n", s.Invoke)
	fmt.Fprintf(&b, "    func value        %6d\n", s.FuncValue)

	if s.Dynamic == 0 {
		b.WriteString("\n  No dynamic sites: resolving through VTA cannot change any verdict.\n")
		return b.String()
	}

	b.WriteString("\n  VTA callee-set size at dynamic sites:\n")
	keys := []string{"0 (unresolved)", "1", "2-3", "4-10", ">10"}
	for _, k := range keys {
		if n, ok := s.Buckets[k]; ok && n > 0 {
			fmt.Fprintf(&b, "    %-16s %6d  %5.1f%% of dynamic\n", k, n, 100*float64(n)/float64(s.Dynamic))
		}
	}
	fmt.Fprintf(&b, "    max set size     %6d\n", s.MaxSetSize)
	fmt.Fprintf(&b, "    mean set size    %8.2f\n", float64(s.TotalEdges)/float64(s.Dynamic))

	fmt.Fprintf(&b, "\n  actionable (1-3 callees)   %6d  %5.1f%% of dynamic\n",
		s.SmallSets, 100*float64(s.SmallSets)/float64(s.Dynamic))
	fmt.Fprintf(&b, "  all callees have bodies    %6d  %5.1f%% of dynamic\n",
		s.WithBodies, 100*float64(s.WithBodies)/float64(s.Dynamic))
	return b.String()
}

