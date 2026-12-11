package ttt

import (
	"fmt"
	"math"
)

// Trial is one measurement of a sweep: for a given depth N, the input size, the
// observed cost, and whether the run was cut off by a cap or watchdog.
//
// A censored trial means the true cost is >= Cost — a right-censored data point,
// and the strongest single piece of blow-up evidence available, because it says
// the curve left the measurable range while a smaller depth did not.
type Trial struct {
	N        int
	Size     float64 // bytes of the input
	Cost     float64 // work proxy: segments, nodes, allocations, milliseconds
	Censored bool
}

// Kind labels how cost grows as a function of input size.
type Kind string

const (
	Linear       Kind = "LINEAR"
	Polynomial   Kind = "POLYNOMIAL"
	Exponential  Kind = "EXPONENTIAL"
	Blowup       Kind = "BLOWUP"
	Inconclusive Kind = "INCONCLUSIVE"
)

// Classification is the verdict for one sweep.
type Classification struct {
	Kind   Kind
	Degree float64 // power-law exponent; +Inf for EXPONENTIAL and BLOWUP
	R2     float64 // R^2 of the winning fit
	Detail string
}

// IsSuperLinear reports the DoS-relevant condition: cost grows faster than input.
func (c Classification) IsSuperLinear(minDegree float64) bool {
	switch c.Kind {
	case Blowup, Exponential:
		return true
	case Polynomial:
		return c.Degree >= minDegree
	}
	return false
}

func (c Classification) String() string {
	return fmt.Sprintf("%s (%s, R2=%.3f)", c.Kind, c.Detail, c.R2)
}

// Thresholds, matching the Java harness so the labels mean the same thing in
// both ecosystems. No absolute time threshold is used anywhere, which is what
// makes a verdict hardware-independent.
const (
	superlinearSlope = 1.30
	linearLo         = 0.70
	linearHi         = 1.30
	goodFit          = 0.95
	minPoints        = 4
)

// Classify is a Go port of the Java harness's GrowthClassifier
// (io.github.ssc_fort.ttt.harness.GrowthClassifier), with identical thresholds
// and decision order. go-ttt previously had no equivalent, which is why its
// findings carried measurement tables but no comparable label.
//
// Procedure:
//
//  1. If a trial was censored while a smaller depth finished, that is decisive
//     blow-up evidence.
//  2. Otherwise fit two models of cost against size by least squares — a power
//     law (log cost vs log size; the slope is the polynomial degree) and an
//     exponential (log cost vs size). The better-fitting, higher-order model wins.
func Classify(trials []Trial) Classification {
	if len(trials) == 0 {
		return Classification{Inconclusive, math.NaN(), math.NaN(), "no trials"}
	}

	// (1) censoring
	lowestN := math.MaxInt
	for _, t := range trials {
		if t.N < lowestN {
			lowestN = t.N
		}
	}
	anyCensored, anyFinite := false, false
	minCensoredN := math.MaxInt
	for _, t := range trials {
		if t.Censored {
			anyCensored = true
			if t.N < minCensoredN {
				minCensoredN = t.N
			}
		} else {
			anyFinite = true
		}
	}
	if anyCensored && anyFinite && minCensoredN > lowestN {
		return Classification{Blowup, math.Inf(1), 1.0,
			fmt.Sprintf("cost hit the cap at n=%d while smaller depths finished", minCensoredN)}
	}

	// (2) fit cost vs size on the finite points
	var size, logSize, logCost []float64
	for _, t := range trials {
		if t.Censored || t.Size <= 0 || t.Cost <= 0 {
			continue
		}
		size = append(size, t.Size)
		logSize = append(logSize, math.Log(t.Size))
		logCost = append(logCost, math.Log(t.Cost))
	}
	if len(size) < minPoints {
		return Classification{Inconclusive, math.NaN(), math.NaN(),
			fmt.Sprintf("only %d usable points", len(size))}
	}

	power := leastSquares(logSize, logCost) // log cost = a + degree*log size
	expo := leastSquares(size, logCost)     // log cost = a + k*size

	if expo.r2 >= goodFit && expo.slope > 0 && expo.r2 >= power.r2 {
		return Classification{Exponential, math.Inf(1), expo.r2,
			fmt.Sprintf("log cost linear in size, k=%.3g", expo.slope)}
	}
	if power.r2 >= goodFit && power.slope >= superlinearSlope {
		return Classification{Polynomial, power.slope, power.r2,
			fmt.Sprintf("cost ~ size^%.2f", power.slope)}
	}
	if power.slope >= linearLo && power.slope <= linearHi {
		return Classification{Linear, power.slope, power.r2,
			fmt.Sprintf("cost ~ size^%.2f", power.slope)}
	}
	return Classification{Inconclusive, power.slope, power.r2,
		fmt.Sprintf("power-law degree %.2f, R2=%.3f", power.slope, power.r2)}
}

type fit struct{ slope, intercept, r2 float64 }

func leastSquares(x, y []float64) fit {
	n := float64(len(x))
	var sx, sy, sxx, sxy, syy float64
	for i := range x {
		sx += x[i]
		sy += y[i]
		sxx += x[i] * x[i]
		sxy += x[i] * y[i]
		syy += y[i] * y[i]
	}
	denom := n*sxx - sx*sx
	slope := 0.0
	if denom != 0 {
		slope = (n*sxy - sx*sy) / denom
	}
	intercept := (sy - slope*sx) / n
	rNum := n*sxy - sx*sy
	rDen := math.Sqrt((n*sxx - sx*sx) * (n*syy - sy*sy))
	r := 0.0
	if rDen != 0 {
		r = rNum / rDen
	}
	return fit{slope, intercept, r * r}
}
