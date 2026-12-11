package ttt

import (
	"math"
	"testing"
)

// Known-answer calibration for the growth oracle, mirroring the four cases the
// Java harness documents. Each sweep grows the input linearly and the cost by a
// known law, so the expected label is not a judgement call.
func TestClassifyKnownAnswers(t *testing.T) {
	sweep := func(cost func(n int) float64) []Trial {
		var ts []Trial
		for n := 1; n <= 12; n++ {
			ts = append(ts, Trial{N: n, Size: float64(100 * n), Cost: cost(n)})
		}
		return ts
	}

	cases := []struct {
		name   string
		trials []Trial
		want   Kind
		super  bool
	}{
		{"linear", sweep(func(n int) float64 { return float64(10 * n) }), Linear, false},
		{"quadratic", sweep(func(n int) float64 { return float64(10 * n * n) }), Polynomial, true},
		{"exponential", sweep(func(n int) float64 { return math.Pow(2, float64(n)) }), Exponential, true},
	}

	for _, c := range cases {
		got := Classify(c.trials)
		if got.Kind != c.want {
			t.Errorf("%s: got %v, want %s", c.name, got, c.want)
		}
		if got.IsSuperLinear(superlinearSlope) != c.super {
			t.Errorf("%s: IsSuperLinear = %v, want %v (%v)", c.name, !c.super, c.super, got)
		}
	}

	// Quadratic must recover degree 2, not merely "some polynomial".
	if got := Classify(cases[1].trials); math.Abs(got.Degree-2) > 0.05 {
		t.Errorf("quadratic: degree %.3f, want ~2.00", got.Degree)
	}
}

// Censoring is decisive on its own: a cut-off trial above a finite one is
// blow-up regardless of what the finite points fit.
func TestClassifyCensoringWins(t *testing.T) {
	ts := []Trial{
		{N: 1, Size: 100, Cost: 10},
		{N: 2, Size: 200, Cost: 20},
		{N: 3, Size: 300, Cost: 30},
		{N: 4, Size: 400, Cost: 40},
		{N: 5, Size: 500, Cost: 1e9, Censored: true},
	}
	got := Classify(ts)
	if got.Kind != Blowup {
		t.Fatalf("got %v, want BLOWUP", got)
	}
	if !got.IsSuperLinear(superlinearSlope) {
		t.Errorf("BLOWUP must be super-linear, got %v", got)
	}

	// ...but censoring at the smallest depth proves nothing: everything was cut
	// off, so there is no smaller finite trial to compare against.
	allCut := []Trial{
		{N: 1, Size: 100, Cost: 1e9, Censored: true},
		{N: 2, Size: 200, Cost: 1e9, Censored: true},
	}
	if got := Classify(allCut); got.Kind == Blowup {
		t.Errorf("all-censored sweep must not claim BLOWUP, got %v", got)
	}
}

// Too few points is INCONCLUSIVE, never a label. A three-point sweep that looks
// exponential is not evidence.
func TestClassifyNeedsEnoughPoints(t *testing.T) {
	ts := []Trial{
		{N: 1, Size: 100, Cost: 2},
		{N: 2, Size: 200, Cost: 4},
		{N: 3, Size: 300, Cost: 8},
	}
	if got := Classify(ts); got.Kind != Inconclusive {
		t.Errorf("got %v, want INCONCLUSIVE", got)
	}
}
