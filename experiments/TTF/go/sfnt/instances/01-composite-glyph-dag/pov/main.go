// Command sfnt-compound-dag measures golang.org/x/image/font/sfnt against TrueType
// fonts whose composite ("compound") glyphs form a shared-node DAG rather than a
// tree — the same payload family as the fontbox disclosure in this repository.
//
// The topology lives in the file, not on the heap: a compound glyph names its
// components by glyph index, so N components can all name the same child. sfnt
// re-reads each referenced glyph from the glyf table, so a chain of L compound
// glyphs each naming its successor N times costs N^L glyph loads while the file
// stays about a kilobyte.
//
// sfnt bounds this with maxCompoundRecursionDepth=8 and maxCompoundStackSize=64,
// the latter shared across the whole descent, so a payload is accepted iff L < 8
// and N*L <= 64. Within that window the reachable worst case is N=9, L=7.
//
// Two modes. By default it measures the pre-built payloads named on the command
// line and prints a table; with -escalate it generates g(n) in process and prints
// the escalating per-level trace every other ecosystem's PoV prints, which is what
// run-all-povs and build-analysis-summary.py classify.
//
//	go run . ../input/dag_N*.ttf
//	go run . -escalate
package main

import (
	"flag"
	"fmt"
	"os"
	"runtime"
	"time"

	"golang.org/x/image/font/sfnt"
	"golang.org/x/image/math/fixed"

	"github.com/ssc-fort/go-ttt/escalate"
	"github.com/ssc-fort/go-ttt/ttfgen"
)

var (
	capGB      = flag.Float64("cap", 0, "abort the load if live heap exceeds this many GB (0 = no watchdog)")
	escalateOn = flag.Bool("escalate", false, "generate g(n) in process and escalate the DAG depth, printing the shared per-level trace")
	fanout     = flag.Int("fanout", 9, "-escalate: components per compound glyph (N). 9 is the largest N reaching L=7 under sfnt's shared compound stack of 64")
	squares    = flag.Int("squares", 1, "-escalate: contours in the leaf glyph — the factor sfnt's compound guards do not bound")
)

func main() {
	flag.Parse()
	if *escalateOn {
		runEscalation()
		return
	}
	if flag.NArg() < 1 {
		fmt.Fprintln(os.Stderr, "usage: sfnt-compound-dag [-cap GB] <font.ttf>...\n       sfnt-compound-dag -escalate [-fanout N] [-squares S]")
		os.Exit(2)
	}
	if *capGB > 0 {
		// The payloads below are predicted to exhaust all available memory. A
		// watchdog demonstrates unbounded growth without taking the machine down
		// with it: every segment is reachable from the slice sfnt is building, so
		// the GC cannot reclaim any of it and crossing the cap is terminal.
		go func() {
			limit := uint64(*capGB * (1 << 30))
			for {
				var m runtime.MemStats
				runtime.ReadMemStats(&m)
				if m.HeapAlloc > limit {
					fmt.Printf("  WATCHDOG: live heap passed %.1f GB and is still growing -> would OOM\n", *capGB)
					os.Exit(3)
				}
				time.Sleep(20 * time.Millisecond)
			}
		}()
	}
	fmt.Printf("%-18s %9s %12s %12s %11s %10s\n", "FONT", "BYTES", "LOAD", "ALLOCATED", "LIVE-HEAP", "SEGMENTS")
	for _, path := range flag.Args() {
		measure(path)
	}
}

// runEscalation sweeps the DAG's depth, which is the dimension the cost is
// exponential in: level L costs N^L leaf resolutions from a file that grows by
// about 8 bytes per level. sfnt's own guards end the sweep — at L=8 the recursion
// depth limit rejects every later payload — so the trace shows the exponential
// curve and then the guard firing, rather than running the machine out of memory.
func runEscalation() {
	if *capGB > 0 {
		go heapWatchdog(*capGB, func(msg string) { escalate.Abort(msg) })
	}
	escalate.Run(escalate.Spec{
		Generate: func(level int) ([]byte, error) {
			return ttfgen.DAG(*fanout, level, *squares), nil
		},
		Consume: func(data []byte) error {
			f, err := sfnt.Parse(data)
			if err != nil {
				return err
			}
			var b sfnt.Buffer
			idx, err := f.GlyphIndex(&b, 'A')
			if err != nil {
				return err
			}
			if idx == 0 {
				return fmt.Errorf("sfnt: no glyph for 'A' in the generated font")
			}
			_, err = f.LoadGlyph(&b, idx, fixed.I(64), nil)
			return err
		},
	})
}

// heapWatchdog reports through report once live heap crosses limitGB. Every segment
// is reachable from the slice sfnt is building, so the GC can reclaim none of it and
// crossing the cap is terminal — aborting demonstrates that without taking the
// machine down.
func heapWatchdog(limitGB float64, report func(string)) {
	limit := uint64(limitGB * (1 << 30))
	for {
		var m runtime.MemStats
		runtime.ReadMemStats(&m)
		if m.HeapAlloc > limit {
			report(fmt.Sprintf("watchdog: live heap passed %.1f GB and is still growing -> would OOM", limitGB))
			return
		}
		time.Sleep(20 * time.Millisecond)
	}
}

func measure(path string) {
	data, err := os.ReadFile(path)
	if err != nil {
		fmt.Printf("%-18s  read error: %v\n", base(path), err)
		return
	}
	f, err := sfnt.Parse(data)
	if err != nil {
		fmt.Printf("%-18s %9d  parse error: %v\n", base(path), len(data), err)
		return
	}

	var b sfnt.Buffer
	// The generator maps the top compound glyph to 'A'.
	idx, err := f.GlyphIndex(&b, 'A')
	if err != nil || idx == 0 {
		fmt.Printf("%-18s %9d  no glyph for 'A' (%v)\n", base(path), len(data), err)
		return
	}

	runtime.GC()
	var before, after runtime.MemStats
	runtime.ReadMemStats(&before)

	start := time.Now()
	segs, err := f.LoadGlyph(&b, idx, fixed.I(64), nil)
	elapsed := time.Since(start)

	runtime.ReadMemStats(&after)
	allocd := int64(after.TotalAlloc - before.TotalAlloc)
	live := int64(after.HeapAlloc)

	if err != nil {
		fmt.Printf("%-18s %9d %12s  rejected: %v\n", base(path), len(data), elapsed.Round(time.Microsecond), err)
		return
	}
	fmt.Printf("%-18s %9d %12s %12s %11s %10d\n",
		base(path), len(data), elapsed.Round(time.Millisecond), human(allocd), human(live), len(segs))
}

func base(p string) string {
	for i := len(p) - 1; i >= 0; i-- {
		if p[i] == '/' {
			return p[i+1:]
		}
	}
	return p
}

func human(n int64) string {
	switch {
	case n > 1<<30:
		return fmt.Sprintf("%.1f GB", float64(n)/(1<<30))
	case n > 1<<20:
		return fmt.Sprintf("%.1f MB", float64(n)/(1<<20))
	case n > 1<<10:
		return fmt.Sprintf("%.1f KB", float64(n)/(1<<10))
	}
	return fmt.Sprintf("%d B", n)
}
