// Package escalate runs a PoV the way the Java, Python and JavaScript PoVs in this
// repository run: generate g(n) for n = 1, 2, 3, …, consume it, and print one line
// per level until the consumer dies or a watchdog fires.
//
// The point of the package is the *output*, not the loop. run-all-povs-<eco>.sh
// classifies a PoV by grepping its stdout, and build-analysis-summary.py regresses
// log(consumed) on level over these exact lines to decide whether a timeout is a
// combinatorial time explosion. Every string below is therefore fixed by the
// protocol, down to the thousands separators and the "ms" label on a microsecond
// count (which is what the Java and Python PoVs print — the classifier fits a slope,
// so the unit only shifts the intercept, but the numbers must stay comparable).
//
// Two failure modes are Go-specific. A stack overflow and an out-of-memory are
// fatal runtime errors, not recoverable panics: the runtime prints "fatal error:
// stack overflow" / "fatal error: out of memory" and the process dies, which is the
// analogue of the uncaught StackOverflowError/OutOfMemoryError the Java PoVs rely
// on. Everything printed here is flushed as it is produced so that trace survives.
package escalate

import (
	"fmt"
	"os"
	"strconv"
	"strings"
	"time"
)

// Spec is one PoV: how to build the input at a given level, and how to feed it to
// the library under test.
type Spec struct {
	// Generate builds g(level). An error here is recorded as a generation-phase
	// failure, exactly as in the other ecosystems' PoVs.
	Generate func(level int) ([]byte, error)

	// Consume runs the trigger API on the generated input. A returned error is the
	// library rejecting the payload — a guard firing, which is the opposite of a
	// blow-up. A panic is recovered and reported the same way.
	Consume func(data []byte) error

	// Timeout defaults to 60s, or to $TTT_TIMEOUT seconds when that is set, matching
	// the watchdog every other ecosystem's PoV uses.
	Timeout time.Duration

	// StopAfterRejections stops escalating once the consumer has refused this many
	// levels in a row (default 3), after which the run idles until the watchdog.
	//
	// Escalating past a guard is not free: a payload family the library rejects
	// produces one "input at level N started" line per level and nothing else, and
	// run-all-povs keeps only the last 6000 lines, so a fast rejection loop scrolls
	// the levels that DID consume — the whole growth curve — out of the report.
	// Stopping preserves them, and the run still ends on the watchdog, so the
	// verdict stays `timeout` rather than becoming an unclassifiable clean exit.
	StopAfterRejections int
}

var state struct {
	level      int
	err        string
	errLevel   int
	errPhase   string
	errDetail  string
	anySuccess bool
}

// Run escalates until something kills the process. It never returns.
func Run(s Spec) {
	timeout := s.Timeout
	if timeout == 0 {
		timeout = 60 * time.Second
		if v := os.Getenv("TTT_TIMEOUT"); v != "" {
			if n, err := strconv.Atoi(v); err == nil && n > 0 {
				timeout = time.Duration(n) * time.Second
			}
		}
	}

	// The watchdog reports and exits; the killer fires later and exits even if the
	// watchdog's own writes are stuck behind a heap explosion or a blocked pipe.
	go func() {
		time.Sleep(timeout)
		fmt.Println("timeout reached")
		reportEnd()
		os.Exit(3)
	}()
	go func() {
		time.Sleep(timeout + 3*time.Second)
		os.Exit(3)
	}()

	stopAfter := s.StopAfterRejections
	if stopAfter == 0 {
		stopAfter = 3
	}

	reported := map[string]bool{}
	consecutive, rejectFrom, rejectLabel := 0, 0, ""
	for level := 1; ; level++ {
		state.level = level
		fmt.Printf("input at level %s started\n", comma(int64(level)))

		var data []byte
		phase := "generation"
		t0 := time.Now()
		err := call(func() error {
			var e error
			data, e = s.Generate(level)
			return e
		})
		if err == nil {
			t1 := time.Now()
			phase = "consumption"
			err = call(func() error { return s.Consume(data) })
			if err == nil {
				state.anySuccess = true
				t2 := time.Now()
				fmt.Printf("input at level %s is %s bytes, generated in %sms and consumed in %sms\n",
					comma(int64(level)), comma(int64(len(data))),
					comma(t1.Sub(t0).Microseconds()), comma(t2.Sub(t1).Microseconds()))
			}
		}
		if err == nil {
			consecutive = 0
			continue
		}

		// A benign per-level failure in generation or consumption: record the first
		// one, and print a bounded report once per distinct kind.
		label := Label(err)
		record(phase, level, label, err.Error())
		if !reported[label] {
			reported[label] = true
			fmt.Println("--- other exception stacktrace started here --- ")
			fmt.Printf("at input level %d (%s)\n", level, phase)
			fmt.Printf("%s: %s\n", label, bounded(err.Error()))
			fmt.Println("--- other exception stacktrace ends here --- ")
		}

		consecutive++
		if consecutive == 1 {
			rejectFrom, rejectLabel = level, label
		}
		if consecutive >= stopAfter {
			// The signal build-analysis-summary.py reads to mark a run as one the
			// consumer refused at the depths reached, rather than a stalled one.
			fmt.Printf("consumer rejected generated inputs; first at level %d: %s\n", rejectFrom, rejectLabel)
			idle()
		}
	}
}

// idle waits for the watchdog after escalation has stopped. It sleeps rather than
// blocking on a channel so the runtime's deadlock detector stays out of it.
func idle() {
	for {
		time.Sleep(time.Second)
	}
}

// Abort ends the run from outside the loop — a heap watchdog, say — leaving the
// same end-state report the timeout path leaves, so the trace is classifiable
// however the run ended.
func Abort(reason string) {
	fmt.Println(reason)
	reportEnd()
	os.Exit(3)
}

// call runs f, turning a panic into an error. A stack overflow or an out-of-memory
// is a fatal runtime error and is NOT recoverable: the process dies, which is what
// the PoV wants to demonstrate.
func call(f func() error) (err error) {
	defer func() {
		if r := recover(); r != nil {
			err = fmt.Errorf("panic: %v", r)
		}
	}()
	return f()
}

func record(phase string, level int, label, detail string) {
	if state.err == "" {
		state.err, state.errLevel, state.errPhase, state.errDetail = label, level, phase, detail
	}
}

// reportEnd re-emits the level reached and the first error at the very end of the
// run, so both survive run-all-povs' tail cap on the captured output. The last line
// is what the runner keys on: `other error:` when nothing ever consumed cleanly (a
// rejected payload family), `note:` when earlier levels did (the verdict stays
// timeout/crash, but the guard that stopped escalation is still visible).
func reportEnd() {
	fmt.Printf("reached level %d\n", state.level)
	if state.err != "" {
		fmt.Println("--- other exception stacktrace started here --- ")
		fmt.Printf("at input level %d (%s)\n", state.errLevel, state.errPhase)
		fmt.Printf("%s: %s\n", state.err, bounded(state.errDetail))
		fmt.Println("--- other exception stacktrace ends here --- ")
		if !state.anySuccess {
			fmt.Printf("other error: %s (first seen at level %d, %s)\n", state.err, state.errLevel, state.errPhase)
		} else {
			fmt.Printf("note: %s first seen at level %d (%s); earlier level(s) consumed cleanly\n",
				state.err, state.errLevel, state.errPhase)
		}
	}
	os.Stdout.Sync()
}

// Label names the failure in one token, because the runner extracts the first word
// after "other error: " as the error type. Go errors mostly carry no useful type —
// errors.New values are all *errors.errorString — so fall back to the message with
// its spaces closed up, which keeps distinct guards distinguishable in the reports.
func Label(err error) string {
	switch t := fmt.Sprintf("%T", err); t {
	case "*errors.errorString", "*fmt.wrapError", "*errors.joinError":
		msg := err.Error()
		if i := strings.IndexByte(msg, ':'); i > 0 && i < 24 {
			msg = msg[i+1:] // drop a "sfnt:"-style package prefix, keep the reason
		}
		msg = strings.TrimSpace(msg)
		if len(msg) > 60 {
			msg = msg[:60]
		}
		return strings.ReplaceAll(msg, " ", "-")
	default:
		return t
	}
}

// bounded keeps a long error message from flooding the captured trace.
func bounded(s string) string {
	const max = 40
	lines := strings.Split(s, "\n")
	if len(lines) > max {
		lines = append(lines[:max], fmt.Sprintf("\t... (%d more line(s))", len(lines)-max))
	}
	return strings.Join(lines, "\n")
}

// comma groups an integer in threes, as Java's %,d and Python's {:,} do.
func comma(n int64) string {
	s := strconv.FormatInt(n, 10)
	sign := ""
	if strings.HasPrefix(s, "-") {
		sign, s = "-", s[1:]
	}
	var b strings.Builder
	for i, c := range s {
		if i > 0 && (len(s)-i)%3 == 0 {
			b.WriteByte(',')
		}
		b.WriteRune(c)
	}
	return sign + b.String()
}
