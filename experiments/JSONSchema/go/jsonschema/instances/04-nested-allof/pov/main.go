// Command jsonschema-04-nested-allof — `allOf` doubling against a valid instance, so every branch must be evaluated rather than short-circuited on the first match — the worst case `anyOf` can avoid.
//
// Runs the shared go-ttt escalation harness: generate g(n), consume it, and print one line per level
// until the consumer dies or the watchdog fires. Every string the harness prints is fixed by the
// protocol run-all-povs-go.sh greps and build-analysis-summary.py regresses over.
//
//	go run .                  # escalate (what run-all-povs-go.sh does)
//	go run . -emit ../input   # regenerate the committed payloads
package main

import (
	"bytes"
	"encoding/json"
	"errors"
	"flag"
	"fmt"
	"os"
	"path/filepath"
	"runtime"
	"strings"
	"time"

	"github.com/santhosh-tekuri/jsonschema/v6"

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

// generate builds g(level): allOf doubling: each level references the previous one twice
func generate(level int) ([]byte, error) {
	n := max(1, level)
	var defs strings.Builder
	defs.WriteString(`"l0":{"type":"integer"}`)
	for k := 1; k <= n; k++ {
		fmt.Fprintf(&defs, `,"l%d":{"allOf":[{"$ref":"#/$defs/l%d"},{"$ref":"#/$defs/l%d"}]}`, k, k-1, k-1)
	}
	schema := fmt.Sprintf(`{"$ref":"#/$defs/l%d","$defs":{%s}}`, n, defs.String())
	return []byte(`{"schema":` + schema + `,"instance":1}`), nil
}

// consume runs the trigger: compile the schema, then validate the instance against it
func consume(data []byte) error {
	var doc struct {
		Schema   json.RawMessage `json:"schema"`
		Instance json.RawMessage `json:"instance"`
	}
	if err := json.Unmarshal(data, &doc); err != nil {
		return err
	}
	sd, err := jsonschema.UnmarshalJSON(bytes.NewReader(doc.Schema))
	if err != nil {
		return err
	}
	id, err := jsonschema.UnmarshalJSON(bytes.NewReader(doc.Instance))
	if err != nil {
		return err
	}
	c := jsonschema.NewCompiler()
	if err := c.AddResource("schema.json", sd); err != nil {
		return err
	}
	sch, err := c.Compile("schema.json")
	if err != nil {
		return err
	}
	// A *ValidationError means the validator did the work and the instance simply did not match —
	// that is a successful consumption, not the library rejecting the payload. Reporting it as an
	// error would make the harness count a rejection and stop escalating after three levels.
	if err := sch.Validate(id); err != nil {
		var ve *jsonschema.ValidationError
		if errors.As(err, &ve) {
			return nil
		}
		return err
	}
	return nil
}

// emit writes g(1..10) into dir, which is how input/ was produced.
func emit(dir string) error {
	for n := 1; n <= 10; n++ {
		b, err := generate(n)
		if err != nil {
			return err
		}
		if err := os.WriteFile(filepath.Join(dir, fmt.Sprintf("nested-allof-%d.json", n)), b, 0o644); err != nil {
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
