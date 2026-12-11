// Command asn1-04-flat-sequence — One DER SEQUENCE with `n` NULL children — width rather than depth, the control for the nesting instances.
//
// Runs the shared go-ttt escalation harness: generate g(n), consume it, and print one line per level
// until the consumer dies or the watchdog fires. Every string the harness prints is fixed by the
// protocol run-all-povs-go.sh greps and build-analysis-summary.py regresses over.
//
//	go run .                  # escalate (what run-all-povs-go.sh does)
//	go run . -emit ../input   # regenerate the committed payloads
package main

import (
	"encoding/asn1"
	"flag"
	"fmt"
	"os"
	"path/filepath"
	"runtime"
	"time"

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

// generate builds g(level): one SEQUENCE with n NULL children — wide, not deep
func generate(level int) ([]byte, error) {
	n := max(1, level)
	var body []byte
	for i := 0; i < n; i++ {
		body = append(body, 0x05, 0x00)
	}
	return append(append([]byte{0x30}, derLen(len(body))...), body...), nil
}

// consume runs the trigger: asn1.Unmarshal parses the outer TLV
func consume(data []byte) error {
	var v asn1.RawValue
	_, err := asn1.Unmarshal(data, &v)
	return err
}

// derNest builds `depth` nested constructed TLVs of the given tag around a NULL, computing the
// definite-length headers innermost-out so the build stays O(n).
func derNest(tag byte, depth int) []byte {
	inner := []byte{0x05, 0x00} // NULL
	headers := [][]byte{}
	length := len(inner)
	for i := 0; i < max(1, depth); i++ {
		h := append([]byte{tag}, derLen(length)...)
		headers = append(headers, h)
		length += len(h)
	}
	out := []byte{}
	for i := len(headers) - 1; i >= 0; i-- {
		out = append(out, headers[i]...)
	}
	return append(out, inner...)
}

// derLen encodes a DER definite length: short form under 128, else long form.
func derLen(n int) []byte {
	if n < 0x80 {
		return []byte{byte(n)}
	}
	var b []byte
	for v := n; v > 0; v >>= 8 {
		b = append([]byte{byte(v & 0xff)}, b...)
	}
	return append([]byte{byte(0x80 | len(b))}, b...)
}

// emit writes g(1..10) into dir, which is how input/ was produced.
func emit(dir string) error {
	for n := 1; n <= 10; n++ {
		b, err := generate(n)
		if err != nil {
			return err
		}
		if err := os.WriteFile(filepath.Join(dir, fmt.Sprintf("flat-sequence-%d.der", n)), b, 0o644); err != nil {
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
