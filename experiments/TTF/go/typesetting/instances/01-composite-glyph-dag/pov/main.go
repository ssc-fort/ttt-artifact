// Command typesetting-composite-dag runs the shared-node composite-glyph DAG
// payloads against github.com/go-text/typesetting/font, the font stack
// richardwilkes/pdfview uses: parseSFNTStream decodes an untrusted PDF's
// FontFile2/FontFile3 stream and the glyph loader walks it from there.
//
// The guard, in font/glyphs.go, descends from the textlayout code (both adapt
// HarfBuzz's hb-ot-glyf-table.hh) and is the same:
//
//	const maxCompositeNesting = 20 // protect against malicious fonts
//	if currentDepth > maxCompositeNesting || int(gid) >= len(f.glyf) { return }
//
// That caps depth but not breadth: the component loop has no count limit and
// nothing bounds the accumulated point slice. Work is the product of the fan-outs
// over up to 20 levels. Compare x/image/font/sfnt, which additionally has
// maxCompoundStackSize=64 constraining the sum of fan-outs along the descent —
// the bound this library lacks.
//
// Because this library and textlayout share ancestry, the sibling package
// ../../../textlayout is one flaw with a common origin rather than a second
// finding; HarfBuzz itself should be checked before either is written up.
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

	gtfont "github.com/go-text/typesetting/font"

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
		fmt.Fprintln(os.Stderr, "usage: typesetting-composite-dag [-cap GB] <font.ttf>...\n       typesetting-composite-dag -escalate")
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

// consume runs the trigger: GlyphData dispatches to the outline path, which walks
// the composite tree — the recursion under test.
func consume(data []byte) error {
	face, err := gtfont.ParseTTF(bytes.NewReader(data))
	if err != nil {
		return err
	}
	// The payload maps 'A' to the top composite glyph.
	gid, ok := face.NominalGlyph('A')
	if !ok {
		return fmt.Errorf("typesetting: no glyph for 'A'")
	}
	if _, ok := face.GlyphData(gid).(gtfont.GlyphOutline); !ok {
		return fmt.Errorf("typesetting: no outline")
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
		name, len(data), "typesetting", elapsed.Round(time.Millisecond), human(int64(after.HeapAlloc)), note)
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
