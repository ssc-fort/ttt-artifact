package main

import (
	"os/exec"
	"strings"
	"testing"
)

// TestCalibration is the known-answer check for the analysis, the counterpart of
// HarnessDemo in the Java implementation. The fixtures package contains two
// topologies that can build a many-to-many graph and one that cannot, and the whole
// value of the aliasing filter rests on telling them apart.
func TestCalibration(t *testing.T) {
	out, err := exec.Command("go", "run", ".", "-pkgs",
		"github.com/ssc-fort/go-ttt/fixtures", "-all").CombinedOutput()
	if err != nil {
		t.Fatalf("go-ttt failed: %v\n%s", err, out)
	}
	got := string(out)

	for _, want := range []struct{ line, why string }{
		{"fixtures.Glyph    Parts  fixtures.Glyph  SELF   SLICE  ALIASABLE",
			"recursive struct whose children come from a lookup table"},
		{"fixtures.Mapping  Kids   fixtures.Node   IFACE  SLICE  ALIASABLE",
			"interface-mediated composite with an anchor table"},
		{"fixtures.Tree     Kids   fixtures.Tree   SELF   SLICE  FRESH-ONLY",
			"negative control: same shape, but only ever fresh allocations"},
	} {
		if !strings.Contains(got, want.line) {
			t.Errorf("missing %s\n  want line: %s\n  got:\n%s", want.why, want.line, got)
		}
	}

	// All three traversals are recursive, take the composite, and are reachable.
	for _, fn := range []string{"Glyph).Count", "Tree).Size", "fixtures.Walk"} {
		if !strings.Contains(got, fn) {
			t.Errorf("traversal %s not detected\n%s", fn, got)
		}
	}
}
