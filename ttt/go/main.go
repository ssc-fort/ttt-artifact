// Command go-ttt runs the three-T's DoS analysis over Go packages.
//
//	go-ttt -pkgs golang.org/x/image/font/sfnt
//	go-ttt -pkgs ./... -entry '^Parse|^Decode' -json
//
// It also accepts the CLI the other analysers in this repository take, so an
// experiment's run-ttt.sh looks the same in every ecosystem:
//
//	go-ttt --package <dir> --entry-func Parse --entry-func Decode --emit-json results/findings.json
package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"go/types"
	"os"
	"path/filepath"
	"regexp"
	"sort"
	"strings"
	"time"

	"golang.org/x/tools/go/packages"
	"golang.org/x/tools/go/ssa"

	"github.com/ssc-fort/go-ttt/ttt"
)

// repeated collects a flag given more than once, as --entry-func is.
type repeated []string

func (r *repeated) String() string     { return strings.Join(*r, ",") }
func (r *repeated) Set(v string) error { *r = append(*r, v); return nil }

// options is what one analysis run needs; the fields map onto the flags below.
type options struct {
	dir, pkgPat, scopePat, entryPat string
	target                          string // what the findings name as the thing analysed
	fanOnly, allComp                bool
	asJSON                          bool   // findings to stdout instead of the report
	emitJSON                        string // findings to this file, report still on stdout
	showRec, showPath               bool
	cgStats, showDrops              bool
}

func main() {
	var (
		pkgPat   = flag.String("pkgs", "", "package pattern to analyse (required, unless --package is given)")
		scopePat = flag.String("scope", "", "regexp on package path defining in-scope types (default: the -pkgs packages)")
		entryPat = flag.String("entry", "", "regexp on function name selecting entry points (default: all exported functions in scope)")
		fanOnly  = flag.Bool("fanout", true, "only report composites whose edge can hold many children (slice/array/map)")
		allComp  = flag.Bool("all", false, "report every composite, including FRESH-ONLY and NO-WRITES ones")
		asJSON   = flag.Bool("json", false, "emit machine-readable findings on stdout instead of the report")
		dir      = flag.String("dir", ".", "directory to load packages from")
		showPath = flag.Bool("paths", false, "show the shortest call path from an entry point to each finding")
		showRec  = flag.Bool("recursive", false, "list every recursive in-scope function, composite or not")
		cgStats  = flag.Bool("cgstats", false, "report static vs dynamic call sites and VTA callee-set sizes, then exit")
		drops    = flag.Bool("taintdrops", false, "report call sites where buffer taint was dropped for want of a static callee")

		// The CLI the Java / PyCG / JS analysers share, so run-ttt.sh is uniform.
		pkgDir   = flag.String("package", "", "directory of the package to analyse; implies -dir <dir> and -pkgs ./...")
		emitJSON = flag.String("emit-json", "", "write the findings JSON to this file (the report still goes to stdout)")
		maxFiles = flag.Int("max-files", 0, "accepted for CLI parity; Go loads whole packages, so there is no per-file budget")

		classify = flag.String("classify", "", "classify the growth curve in a measurements CSV, then exit")
		nCol     = flag.String("n", "levels_L", "-classify: depth column")
		sizeCol  = flag.String("size", "file_bytes", "-classify: input-size column")
		costCol  = flag.String("cost", "segments", "-classify: work-proxy column")
		groupCol = flag.String("group", "", "-classify: column separating independent sweeps")
		censCol  = flag.String("censored", "result", "-classify: outcome column (watchdog abort = censored, library rejection = excluded)")
		matchStr = flag.String("match", "", "-classify: keep only rows containing this substring — one sweep per curve")
	)
	var entryFuncs repeated
	flag.Var(&entryFuncs, "entry-func", "name of an entry-point function; repeatable (alternative to -entry)")
	flag.Parse()

	if *classify != "" {
		if err := classifyCSV(*classify, *nCol, *sizeCol, *costCol, *groupCol, *censCol, *matchStr); err != nil {
			fmt.Fprintln(os.Stderr, "go-ttt:", err)
			os.Exit(1)
		}
		return
	}

	opts := options{
		dir: *dir, pkgPat: *pkgPat, scopePat: *scopePat, entryPat: *entryPat,
		fanOnly: *fanOnly, allComp: *allComp, asJSON: *asJSON, emitJSON: *emitJSON,
		showRec: *showRec, showPath: *showPath, cgStats: *cgStats, showDrops: *drops,
	}
	opts.target = opts.pkgPat
	if *pkgDir != "" {
		opts.dir = *pkgDir
		if opts.pkgPat == "" {
			opts.pkgPat = "./..."
		}
		// The other analysers name the package they were pointed at, not the
		// pattern they expanded it to.
		opts.target = *pkgDir
	}
	if len(entryFuncs) > 0 {
		if opts.entryPat != "" {
			fmt.Fprintln(os.Stderr, "go-ttt: -entry and -entry-func are alternatives; give one or the other")
			os.Exit(2)
		}
		quoted := make([]string, len(entryFuncs))
		for i, n := range entryFuncs {
			quoted[i] = regexp.QuoteMeta(n)
		}
		opts.entryPat = "^(" + strings.Join(quoted, "|") + ")$"
	}
	if *maxFiles > 0 {
		fmt.Fprintln(os.Stderr, "go-ttt: -max-files ignored — the analysis works on whole packages, not a file list")
	}

	if opts.pkgPat == "" {
		flag.Usage()
		os.Exit(2)
	}
	if err := run(opts); err != nil {
		fmt.Fprintln(os.Stderr, "go-ttt:", err)
		os.Exit(1)
	}
}

func run(o options) error {
	dir, pkgPat, scopePat, entryPat := o.dir, o.pkgPat, o.scopePat, o.entryPat
	start := time.Now()

	cfg := &packages.Config{
		Mode: packages.NeedName | packages.NeedFiles | packages.NeedCompiledGoFiles |
			packages.NeedImports | packages.NeedDeps | packages.NeedTypes |
			packages.NeedSyntax | packages.NeedTypesInfo | packages.NeedModule,
		Dir: dir,
	}
	pkgs, err := packages.Load(cfg, pkgPat)
	if err != nil {
		return err
	}
	if n := packages.PrintErrors(pkgs); n > 0 {
		return fmt.Errorf("%d package load errors", n)
	}
	if len(pkgs) == 0 {
		return fmt.Errorf("no packages matched %q", pkgPat)
	}

	// Scope: which types count as containers, and which functions as ours.
	scope := map[string]bool{}
	for _, p := range pkgs {
		scope[p.PkgPath] = true
	}
	var scopeRe *regexp.Regexp
	if scopePat != "" {
		if scopeRe, err = regexp.Compile(scopePat); err != nil {
			return err
		}
	}
	inScopePath := func(path string) bool {
		if scopeRe != nil {
			return scopeRe.MatchString(path)
		}
		return scope[path]
	}
	inScopeType := func(n *types.Named) bool {
		return n.Obj().Pkg() != nil && inScopePath(n.Obj().Pkg().Path())
	}
	inScopeFn := func(f *ssa.Function) bool {
		return f.Pkg != nil && f.Pkg.Pkg != nil && inScopePath(f.Pkg.Pkg.Path())
	}

	fset := pkgs[0].Fset

	// T1 — Topology.
	composites := ttt.DetectComposites(pkgs, fset, inScopeType)

	// T2 — Traversal. Needs SSA and a call graph.
	cg, err := ttt.BuildCG(pkgs)
	if err != nil {
		return err
	}
	traversals := ttt.DetectTraversals(cg, composites, fset, inScopeFn)

	if o.cgStats {
		fmt.Print(ttt.CollectCGStats(cg, inScopeFn))
		return nil
	}

	// T3 — Trigger.
	entries := entryPoints(cg, inScopeFn, entryPat)
	ttt.MarkTriggered(cg, traversals, entries)

	// Second topology form: recursion driven by the input bytes, not the heap.
	ttt.CollectTaintDrops = o.showDrops
	bufs := ttt.AnalyzeBufferRecursion(cg, fset, inScopeFn)
	if o.showDrops {
		printTaintDrops()
	}
	ttt.MarkBufferTriggered(cg, bufs, entries)

	// The Go-specific discriminator.
	aliases := ttt.AnalyzeAliasing(cg, composites, fset)

	// Diagnostic: recursion without a composite type means the traversal descends
	// through something other than the heap — a byte buffer re-read by index, say —
	// which the type-graph Topology check cannot see.
	if o.showRec {
		fmt.Println("RECURSIVE IN-SCOPE FUNCTIONS")
		var names []string
		for _, f := range cg.Funcs() {
			if inScopeFn(f) && cg.IsRecursive(f) {
				names = append(names, f.String())
			}
		}
		sort.Strings(names)
		for _, n := range names {
			fmt.Println("  " + n)
		}
		fmt.Println()
	}

	if o.showPath {
		fmt.Println("TRIGGER PATHS")
		for _, t := range traversals {
			printPath(cg, entries, t.Func)
		}
		for _, b := range bufs {
			printPath(cg, entries, b.Func)
		}
		fmt.Println()
	}

	rep := buildReport(o.target, cg, composites, aliases, traversals, bufs, entries,
		o.fanOnly, o.allComp, time.Since(start).Milliseconds())

	if o.emitJSON != "" {
		if err := writeJSON(o.emitJSON, rep); err != nil {
			return err
		}
	}
	if o.asJSON {
		enc := json.NewEncoder(os.Stdout)
		enc.SetIndent("", "  ")
		return enc.Encode(rep)
	}
	printReport(rep)
	return nil
}

// writeJSON emits the findings where --emit-json asked for them, creating the
// results directory the other analysers' run-ttt.sh scripts write into.
func writeJSON(path string, rep Report) error {
	if d := filepath.Dir(path); d != "" && d != "." {
		if err := os.MkdirAll(d, 0o755); err != nil {
			return err
		}
	}
	f, err := os.Create(path)
	if err != nil {
		return err
	}
	defer f.Close()
	enc := json.NewEncoder(f)
	enc.SetIndent("", "  ")
	return enc.Encode(rep)
}

// entryPoints selects the functions a trigger can start from: every exported
// in-scope function and method, or those matching -entry.
func entryPoints(cg *ttt.CG, inScopeFn func(*ssa.Function) bool, pat string) []*ssa.Function {
	var re *regexp.Regexp
	if pat != "" {
		re = regexp.MustCompile(pat)
	}
	var out []*ssa.Function
	for _, f := range cg.Funcs() {
		if !inScopeFn(f) {
			continue
		}
		name := f.Name()
		if re != nil {
			if re.MatchString(name) {
				out = append(out, f)
			}
			continue
		}
		if name != "" && strings.ToUpper(name[:1]) == name[:1] && name[0] != '_' {
			out = append(out, f)
		}
	}
	return out
}

// printPath shows how an entry point reaches a reported traversal.
func printPath(cg *ttt.CG, entries []*ssa.Function, target *ssa.Function) {
	path := cg.PathFrom(entries, target)
	if len(path) == 0 {
		fmt.Printf("  %s: UNREACHABLE from any entry point\n", target.Name())
		return
	}
	names := make([]string, len(path))
	for i, f := range path {
		names[i] = f.RelString(nil)
	}
	fmt.Printf("  %s\n", strings.Join(names, "\n    -> "))
}

// printTaintDrops reports the false-negative exposure of the buffer pass: call
// sites dropped for want of a static callee while an argument already carried
// input-derived taint. Each one is a chain from a []byte parameter toward a
// recursive call that the analysis stopped following.
func printTaintDrops() {
	d := ttt.LastTaintDrops
	fmt.Printf("TAINT DROPS ON LIVE CHAINS: %d\n", len(d))
	if len(d) == 0 {
		fmt.Println("  none — no buffer traversal can have been missed this way.")
		fmt.Println()
		return
	}
	recoverable := 0
	for _, x := range d {
		if x.Resolved > 0 {
			recoverable++
		}
		fmt.Printf("  %-22s %-16s tainted-args=%d  vta-callees=%d  %s\n",
			x.In, x.Kind, x.TaintedArg, x.Resolved, x.Pos)
	}
	fmt.Printf("  %d of %d resolvable from the existing VTA call graph\n\n", recoverable, len(d))
}
