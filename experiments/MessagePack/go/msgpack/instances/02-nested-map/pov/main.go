// Command msgpack-02-nested-map — `n` nested MessagePack `fixmap(1)` items, each with an integer key.
//
// Runs the shared go-ttt escalation harness: generate g(n), consume it, and print one line per level
// until the consumer dies or the watchdog fires. Every string the harness prints is fixed by the
// protocol run-all-povs-go.sh greps and build-analysis-summary.py regresses over.
//
//	go run .                  # escalate (what run-all-povs-go.sh does)
//	go run . -emit ../input   # regenerate the committed payloads
package main

import (
	"flag"
	"fmt"
	"os"
	"path/filepath"
	"runtime"
	"time"

	"github.com/vmihailenco/msgpack/v5"

	"github.com/ssc-fort/go-ttt/escalate"
)

var (
	capGB      = flag.Float64("cap", 4, "abort the run if live heap exceeds this many GB (0 = no watchdog)")
	escalateOn = flag.Bool("escalate", false, "accepted for runner parity; escalation is the default mode")
	emitDir    = flag.String("emit", "", "write g(1..10) to this directory instead of escalating")
)

func main() {
	flag.Parse()
	_ = *escalateOn
	if *emitDir != "" {
		if err := emit(*emitDir); err != nil {
			fmt.Fprintln(os.Stderr, "emit:", err)
			os.Exit(1)
		}
		return
	}
	// Go has no hard heap cap (GOMEMLIMIT is a GC target), so the PoV's own watchdog is the only
	// bound. run-all-povs-go.sh reports a watchdog abort as out-of-memory.
	if *capGB > 0 {
		go heapWatchdog(*capGB, escalate.Abort)
	}
	escalate.Run(escalate.Spec{Generate: generate, Consume: consume})
}

// generate builds g(level): n nested fixmap(1) items, each keyed by the one-char string "k"
// (decoding into an any yields map[string]interface{}, so integer keys are rejected)
func generate(level int) ([]byte, error) {
	n := max(1, level)
	b := []byte{0x80}
	for i := 0; i < n; i++ {
		b = append([]byte{0x81, 0xA1, 0x6B}, b...) // fixmap(1), key fixstr "k"
	}
	return b, nil
}

// consume runs the trigger: msgpack.Unmarshal decodes the item tree into an any
func consume(data []byte) error {
	var v any
	return msgpack.Unmarshal(data, &v)
}

// emit writes g(1..10) into dir, which is how input/ was produced.
func emit(dir string) error {
	for n := 1; n <= 10; n++ {
		b, err := generate(n)
		if err != nil {
			return err
		}
		if err := os.WriteFile(filepath.Join(dir, fmt.Sprintf("nested-map-%d.msgpack", n)), b, 0o644); err != nil {
			return err
		}
	}
	return nil
}

// heapWatchdog reports through report once live heap crosses limitGB. What the parser accumulates
// stays reachable, so the GC reclaims none of it and crossing the cap is terminal.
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
