package main

import (
	"testing"

	"golang.org/x/image/font/sfnt"
	"golang.org/x/image/math/fixed"

	"github.com/ssc-fort/go-ttt/ttfgen"
)

// TestGeneratorKnownAnswers pins the in-process generator against the segment counts
// measured from the fontTools-built payloads in ../input (see measurements.csv). If
// the Go generator builds a different DAG from make_dag_ttf.py, these numbers move.
//
// The test lives here rather than beside ttfgen because it needs the target library,
// and the analyser module must not depend on anything it analyses.
func TestGeneratorKnownAnswers(t *testing.T) {
	for _, tc := range []struct {
		name                    string
		fanout, levels, squares int
		segments                int
	}{
		{"dag_N9_L3", 9, 3, 1, 3645},
		{"dag_N9_L4", 9, 4, 1, 32805},
		{"dag_N9_L5", 9, 5, 1, 295245},
		{"fat_N9_L4_S25", 9, 4, 25, 820125},
	} {
		t.Run(tc.name, func(t *testing.T) {
			segs, err := loadTop(ttfgen.DAG(tc.fanout, tc.levels, tc.squares))
			if err != nil {
				t.Fatalf("loading the generated font: %v", err)
			}
			if len(segs) != tc.segments {
				t.Errorf("segments = %d, want %d", len(segs), tc.segments)
			}
			f := ttfgen.Font{Fanout: tc.fanout, Levels: tc.levels, Squares: tc.squares}
			if got := f.Segments(); got != tc.segments {
				t.Errorf("predicted Segments() = %d, want %d", got, tc.segments)
			}
		})
	}
}

// TestGuardsStillFire is the negative control: the generated family must remain the
// one sfnt's own limits reject, or the escalation would be measuring nothing.
func TestGuardsStillFire(t *testing.T) {
	// Fan-outs summing to 100 exceed maxCompoundStackSize = 64.
	if _, err := loadTop(ttfgen.DAG(20, 5, 1)); err == nil {
		t.Fatal("LoadGlyph accepted N=20 L=5; the compound stack guard should have rejected it")
	}
	// Depth 8 exceeds maxCompoundRecursionDepth = 8.
	if _, err := loadTop(ttfgen.DAG(2, 9, 1)); err == nil {
		t.Fatal("LoadGlyph accepted L=9; the recursion-depth guard should have rejected it")
	}
}

func loadTop(data []byte) ([]sfnt.Segment, error) {
	f, err := sfnt.Parse(data)
	if err != nil {
		return nil, err
	}
	var b sfnt.Buffer
	idx, err := f.GlyphIndex(&b, 'A')
	if err != nil {
		return nil, err
	}
	return f.LoadGlyph(&b, idx, fixed.I(64), nil)
}
