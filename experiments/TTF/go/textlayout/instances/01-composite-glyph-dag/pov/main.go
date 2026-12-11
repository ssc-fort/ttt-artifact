// Command textlayout-composite-dag runs the shared-node composite-glyph DAG
// payloads against github.com/benoitkugler/textlayout/fonts/truetype, the font
// stack andybalholm/giopdf uses: an untrusted PDF's FontDescriptor/FontFile2
// stream reaches the glyph loader through importPDFFont -> SimpleFontFromSFNT ->
// LoadGlyph.
//
// The guard, in fonts/truetype/metrics.go, is:
//
//	const maxCompositeNesting = 20 // protect against malicious fonts
//	if currentDepth > maxCompositeNesting || int(gid) >= len(f.glyf) { return }
//
// That caps depth but not breadth: parseCompositeGlyphData loops over every
// component with no count limit, and nothing bounds the accumulated point slice.
// Work is the product of the fan-outs over up to 20 levels. Compare
// x/image/font/sfnt, which additionally has maxCompoundStackSize=64 constraining
// the sum of fan-outs along the descent — the bound this library lacks, and the
// only thing holding sfnt's total expansion to 5.3M.
//
// Two modes: measure the pre-built payloads named on the command line, or
// -escalate to generate g(n) in process and print the shared per-level trace.
//
//	go run . -cap 6 ../input/dag_N50_L5.ttf
//	go run . -escalate
package main

import (
	"bytes"
	"flag"
	"fmt"
	"os"
	"runtime"
	"time"

	bktruetype "github.com/benoitkugler/textlayout/fonts/truetype"

	"github.com/ssc-fort/go-ttt/escalate"
	"github.com/ssc-fort/go-ttt/ttfgen"
)

var (
	capGB      = flag.Float64("cap", 0, "abort a trial if live heap exceeds this many GB (0 = no watchdog; 4 under -escalate)")
	escalateOn = flag.Bool("escalate", false, "generate g(n) in process and escalate the DAG depth, printing the shared per-level trace")
	fanout     = flag.Int("fanout", 9, "-escalate: components per compound glyph (N)")
	squares    = flag.Int("squares", 1, "-escalate: contours in the leaf glyph")
)

func main() {
	flag.Parse()
	if *escalateOn {
		runEscalation()
		return
	}
	if flag.NArg() < 1 {
		fmt.Fprintln(os.Stderr, "usage: textlayout-composite-dag [-cap GB] <font.ttf>...\n       textlayout-composite-dag -escalate")
		os.Exit(2)
	}
	if *capGB > 0 {
		go heapWatchdog(*capGB, func(msg string) { fmt.Println(msg); os.Exit(3) })
	}
	fmt.Printf("%-22s %8s  %-12s %10s %12s\n", "FONT", "BYTES", "LIBRARY", "LOAD", "LIVE-HEAP")
	for _, path := range flag.Args() {
		data, err := os.ReadFile(path)
		if err != nil {
			fmt.Printf("%-22s  read error: %v\n", base(path), err)
			continue
		}
		measure(base(path), data)
	}
}

// runEscalation sweeps the DAG's depth. Nothing stops the sweep from within —
// that is the finding: where sfnt rejects level 8, this library expands it. The
// run ends at the heap cap (default 4 GB), standing in for the OOM that would
// otherwise take the machine down; in Go an out-of-memory is process death, not
// a recoverable error.
func runEscalation() {
	limit := *capGB
	if limit == 0 {
		limit = 4
	}
	go heapWatchdog(limit, escalate.Abort)

	escalate.Run(escalate.Spec{
		Generate: func(level int) ([]byte, error) { return ttfgen.DAG(*fanout, level, *squares), nil },
		Consume:  consume,
	})
}

// consume runs the trigger: GlyphData walks the composite tree via
// getPointsForGlyph, which is the recursion under test.
func consume(data []byte) error {
	f, err := bktruetype.Parse(bytes.NewReader(data))
	if err != nil {
		return err
	}
	// The payload maps 'A' to the top composite glyph.
	gid, ok := f.NominalGlyph('A')
	if !ok {
		return fmt.Errorf("textlayout: no glyph for 'A'")
	}
	if f.GlyphData(gid, 0, 0) == nil {
		return fmt.Errorf("textlayout: no glyph data")
	}
	return nil
}

func measure(name string, data []byte) {
	runtime.GC()
	var before, after runtime.MemStats
	runtime.ReadMemStats(&before)
	start := time.Now()
	err := consume(data)
	elapsed := time.Since(start)
	runtime.ReadMemStats(&after)

	note := ""
	if err != nil {
		note = err.Error()
	}
	fmt.Printf("%-22s %8d  %-12s %10s %12s  %s\n",
		name, len(data), "textlayout", elapsed.Round(time.Millisecond), human(int64(after.HeapAlloc)), note)
}

// heapWatchdog reports through report once live heap crosses limitGB. Every
// accumulated point is reachable from the slice the library is building, so the
// GC reclaims none of it and crossing the cap is terminal.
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
