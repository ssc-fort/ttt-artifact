package main

import (
	"encoding/csv"
	"fmt"
	"os"
	"sort"
	"strconv"
	"strings"

	"github.com/ssc-fort/go-ttt/ttt"
)

// outcome is what a harness's result column is actually saying. The three cases
// must not be conflated, and the middle one has no analogue in the Java harness:
//
//	finite    the run completed and the cost is a real number
//	censored  a watchdog cut it off — the true cost is >= what was recorded,
//	          which above a finite trial is decisive blow-up evidence
//	rejected  the library refused the payload. Its guard fired. That is the
//	          opposite of blow-up and the row is not a data point at all —
//	          scoring it as censored would report a working defence as a bug.
type outcome int

const (
	finite outcome = iota
	censored
	rejected
)

func classifyOutcome(s string) outcome {
	l := strings.ToLower(strings.TrimSpace(s))
	switch {
	case strings.Contains(l, "reject"), strings.Contains(l, "refused"), strings.Contains(l, "unsupported"):
		return rejected
	case strings.Contains(l, "abort"), strings.Contains(l, "watchdog"),
		strings.Contains(l, "timeout"), strings.Contains(l, "killed"), strings.Contains(l, "oom"):
		return censored
	}
	return finite
}

// classifyCSV labels the growth curve of a measured sweep, so a go-ttt finding
// carries the same LINEAR / POLYNOMIAL / EXPONENTIAL / BLOWUP verdict as the
// Java and Python arms rather than a bare table of numbers.
//
//	go-ttt -classify experiments/TTF/go/sfnt/instances/01-composite-glyph-dag/measurements.csv \
//	    -match dag_N9_L \
//	       -n levels_L -size file_bytes -cost segments
//
// One curve is one sweep: exactly one parameter varying. A file holding several
// sweeps needs -match (substring on the whole row) or -group (a column that
// separates them); mixing them silently fits a curve through unrelated points.
func classifyCSV(path, nCol, sizeCol, costCol, groupCol, censoredCol, match string) error {
	f, err := os.Open(path)
	if err != nil {
		return err
	}
	defer f.Close()

	rows, err := csv.NewReader(f).ReadAll()
	if err != nil {
		return err
	}
	if len(rows) < 2 {
		return fmt.Errorf("%s: no data rows", path)
	}

	col := map[string]int{}
	for i, h := range rows[0] {
		col[strings.TrimSpace(h)] = i
	}
	need := func(name string) (int, error) {
		i, ok := col[name]
		if !ok {
			return 0, fmt.Errorf("no column %q in %s (have: %s)", name, path, strings.Join(rows[0], ", "))
		}
		return i, nil
	}
	ni, err := need(nCol)
	if err != nil {
		return err
	}
	si, err := need(sizeCol)
	if err != nil {
		return err
	}
	ci, err := need(costCol)
	if err != nil {
		return err
	}
	gi, ei := -1, -1
	if groupCol != "" {
		if gi, err = need(groupCol); err != nil {
			return err
		}
	}
	if censoredCol != "" {
		if ei, err = need(censoredCol); err != nil {
			return err
		}
	}

	groups := map[string][]ttt.Trial{}
	rejectedBy := map[string]int{}
	var order []string
	for _, r := range rows[1:] {
		if len(r) <= si || len(r) <= ci || len(r) <= ni {
			continue
		}
		if match != "" && !strings.Contains(strings.Join(r, ","), match) {
			continue
		}
		key := "all"
		if gi >= 0 && len(r) > gi {
			key = groupCol + "=" + strings.TrimSpace(r[gi])
		}
		if _, seen := groups[key]; !seen {
			order = append(order, key)
			groups[key] = nil
		}

		out := finite
		if ei >= 0 && len(r) > ei {
			out = classifyOutcome(r[ei])
		}
		if out == rejected {
			rejectedBy[key]++
			continue // the guard held: not a point on this curve
		}

		n, err1 := strconv.Atoi(strings.TrimSpace(r[ni]))
		size, err2 := strconv.ParseFloat(strings.TrimSpace(r[si]), 64)
		// A censored row may record a lower bound like ">1180980000".
		cost, err3 := strconv.ParseFloat(strings.TrimLeft(strings.TrimSpace(r[ci]), ">~"), 64)
		if err1 != nil || err2 != nil || (err3 != nil && out != censored) {
			continue
		}
		groups[key] = append(groups[key], ttt.Trial{
			N: n, Size: size, Cost: cost, Censored: out == censored,
		})
	}
	if len(groups) == 0 {
		return fmt.Errorf("%s: no usable rows", path)
	}
	sort.Strings(order)

	fmt.Printf("GROWTH — %s\n", path)
	fmt.Printf("  cost=%s  size=%s  depth=%s", costCol, sizeCol, nCol)
	if match != "" {
		fmt.Printf("  match=%q", match)
	}
	fmt.Println()
	for _, k := range order {
		c := ttt.Classify(groups[k])
		flag := " "
		if c.IsSuperLinear(1.30) {
			flag = "*"
		}
		note := ""
		if n := rejectedBy[k]; n > 0 {
			note = fmt.Sprintf("  [%d rejected by the library, excluded]", n)
		}
		fmt.Printf("  %s %-20s %-12s pts=%-3d %s%s\n", flag, k, c.Kind, len(groups[k]), c.Detail, note)
	}
	fmt.Println("\n  * = super-linear: cost grows faster than the input.")
	return nil
}
