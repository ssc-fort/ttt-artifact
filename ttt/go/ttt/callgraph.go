package ttt

import (
	"sort"

	"golang.org/x/tools/go/callgraph"
	"golang.org/x/tools/go/callgraph/cha"
	"golang.org/x/tools/go/callgraph/vta"
	"golang.org/x/tools/go/packages"
	"golang.org/x/tools/go/ssa"
	"golang.org/x/tools/go/ssa/ssautil"
)

// CG is the call-graph model: recursion detection via strongly-connected
// components, and reachability from entry points. Direct port of CallGraphModel
// from the Java implementation; the SCC and BFS logic are language-agnostic.
type CG struct {
	Prog  *ssa.Program
	Graph *callgraph.Graph

	scc     map[*ssa.Function]int
	sccSize map[int]int
	self    map[*ssa.Function]bool
}

// BuildCG constructs the SSA form of pkgs and a VTA call graph over it.
//
// VTA (variable type analysis) is the precision/cost sweet spot in Go and is what
// govulncheck uses. The Java implementation's equivalent choice is CHA; VTA refines
// a CHA graph, so this is strictly the more precise starting point. Go has no
// maintained field-sensitive points-to analysis, so the heap-access-path refinement
// noted in the Java README has no turnkey equivalent here.
func BuildCG(pkgs []*packages.Package) (*CG, error) {
	prog, _ := ssautil.Packages(pkgs, ssa.InstantiateGenerics)
	prog.Build()

	funcs := ssautil.AllFunctions(prog)
	g := vta.CallGraph(funcs, cha.CallGraph(prog))
	g.DeleteSyntheticNodes()

	c := &CG{Prog: prog, Graph: g, self: make(map[*ssa.Function]bool)}
	c.computeSCC()
	return c, nil
}

// IsRecursive reports whether f participates in a call cycle — either a direct
// self-call or a larger strongly-connected component of mutually recursive
// functions. This is the Traversal precondition of Definition 5.
func (c *CG) IsRecursive(f *ssa.Function) bool {
	if c.self[f] {
		return true
	}
	id, ok := c.scc[f]
	return ok && c.sccSize[id] > 1
}

// SameCycle reports whether a and b are in the same recursion cycle, so a call from
// a to b is a recursive descent rather than an ordinary call.
func (c *CG) SameCycle(a, b *ssa.Function) bool {
	if a == b {
		return true
	}
	ia, oka := c.scc[a]
	ib, okb := c.scc[b]
	return oka && okb && ia == ib && c.sccSize[ia] > 1
}

// Funcs returns every function in the call graph in a stable order.
//
// callgraph.Graph.Nodes is a map, so ranging it directly makes the analysis
// output depend on Go's randomised map iteration: the same binary on the same
// input reports different evidence lines and source positions run to run. Every
// pass that produces output iterates this instead.
func (c *CG) Funcs() []*ssa.Function {
	out := make([]*ssa.Function, 0, len(c.Graph.Nodes))
	for f := range c.Graph.Nodes {
		if f != nil {
			out = append(out, f)
		}
	}
	sort.Slice(out, func(i, j int) bool { return out[i].String() < out[j].String() })
	return out
}

// OutEdges returns f's call-graph edges in a stable order: by call-site position,
// then callee name. Callers that pick one edge — the shortest path search, the
// buffer-traversal report — need this to pick the same one every run.
func (c *CG) OutEdges(f *ssa.Function) []*callgraph.Edge {
	n := c.Graph.Nodes[f]
	if n == nil {
		return nil
	}
	out := make([]*callgraph.Edge, len(n.Out))
	copy(out, n.Out)
	sort.SliceStable(out, func(i, j int) bool {
		pi, pj := edgeKey(out[i]), edgeKey(out[j])
		if pi != pj {
			return pi < pj
		}
		return calleeName(out[i]) < calleeName(out[j])
	})
	return out
}

func edgeKey(e *callgraph.Edge) int {
	if e == nil || e.Site == nil {
		return -1
	}
	return int(e.Site.Common().Pos())
}

func calleeName(e *callgraph.Edge) string {
	if e == nil || e.Callee == nil || e.Callee.Func == nil {
		return ""
	}
	return e.Callee.Func.String()
}

// ReachableFrom returns the functions reachable from entries in the call graph.
// A traversal reachable from an entry point is a Trigger (Definition 6).
func (c *CG) ReachableFrom(entries []*ssa.Function) map[*ssa.Function]bool {
	seen := make(map[*ssa.Function]bool)
	var queue []*ssa.Function
	for _, e := range entries {
		if e != nil && !seen[e] {
			seen[e] = true
			queue = append(queue, e)
		}
	}
	for len(queue) > 0 {
		f := queue[0]
		queue = queue[1:]
		n := c.Graph.Nodes[f]
		if n == nil {
			continue
		}
		for _, e := range n.Out {
			callee := e.Callee.Func
			if callee != nil && !seen[callee] {
				seen[callee] = true
				queue = append(queue, callee)
			}
		}
	}
	return seen
}

// computeSCC runs Tarjan's algorithm iteratively over the call graph. Iterative
// rather than recursive because the call graph of a real library is deep enough to
// blow a recursive implementation's stack — which is, pleasingly, the same failure
// mode this tool exists to find.
func (c *CG) computeSCC() {
	c.scc = make(map[*ssa.Function]int)
	c.sccSize = make(map[int]int)

	index := make(map[*callgraph.Node]int)
	low := make(map[*callgraph.Node]int)
	onStack := make(map[*callgraph.Node]bool)
	var stack []*callgraph.Node
	next, nscc := 0, 0

	type frame struct {
		n *callgraph.Node
		i int
	}

	for _, rf := range c.Funcs() {
		root := c.Graph.Nodes[rf]
		if _, done := index[root]; done {
			continue
		}
		work := []frame{{root, 0}}
		index[root], low[root] = next, next
		next++
		stack = append(stack, root)
		onStack[root] = true

		for len(work) > 0 {
			top := &work[len(work)-1]
			if top.i < len(top.n.Out) {
				succ := top.n.Out[top.i].Callee
				top.i++
				if _, ok := index[succ]; !ok {
					index[succ], low[succ] = next, next
					next++
					stack = append(stack, succ)
					onStack[succ] = true
					work = append(work, frame{succ, 0})
				} else if onStack[succ] {
					if index[succ] < low[top.n] {
						low[top.n] = index[succ]
					}
				}
				continue
			}

			// n is finished: close its SCC if it is a root, then fold into parent.
			n := top.n
			work = work[:len(work)-1]
			if low[n] == index[n] {
				for {
					m := stack[len(stack)-1]
					stack = stack[:len(stack)-1]
					onStack[m] = false
					if m.Func != nil {
						c.scc[m.Func] = nscc
						c.sccSize[nscc]++
					}
					if m == n {
						break
					}
				}
				nscc++
			}
			if len(work) > 0 {
				p := work[len(work)-1].n
				if low[n] < low[p] {
					low[p] = low[n]
				}
			}
		}
	}

	// Self-edges are not visible in SCC size, so record them separately.
	for f, n := range c.Graph.Nodes {
		for _, e := range n.Out {
			if e.Callee == n {
				c.self[f] = true
			}
		}
	}
}

// PathFrom returns the shortest call path from one of entries to target, or nil if
// target is unreachable. A Trigger claim is only as good as the path backing it:
// "reachable from some exported function" is weak if that function is itself
// internal plumbing, so the path names the API an attacker would actually call.
func (c *CG) PathFrom(entries []*ssa.Function, target *ssa.Function) []*ssa.Function {
	if target == nil {
		return nil
	}
	prev := make(map[*ssa.Function]*ssa.Function)
	seen := make(map[*ssa.Function]bool)
	var queue []*ssa.Function
	for _, e := range entries {
		if e != nil && !seen[e] {
			seen[e] = true
			queue = append(queue, e)
		}
	}
	for len(queue) > 0 {
		f := queue[0]
		queue = queue[1:]
		if f == target {
			var path []*ssa.Function
			for at := f; at != nil; at = prev[at] {
				path = append([]*ssa.Function{at}, path...)
			}
			return path
		}
		for _, e := range c.OutEdges(f) {
			if callee := e.Callee.Func; callee != nil && !seen[callee] {
				seen[callee] = true
				prev[callee] = f
				queue = append(queue, callee)
			}
		}
	}
	return nil
}
