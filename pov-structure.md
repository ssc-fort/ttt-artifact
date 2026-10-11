# PoV Structure — how to build a proof-of-vulnerability

This is the authoritative guide for writing a PoV (proof-of-vulnerability) runner in this repo. Every
PoV — Java (mvn), Python (pypi) or JavaScript (npm) — is a standalone program that **escalates an
attacker-controlled input and reports what breaks**. The three ecosystems share one behavioural
contract so that `run-all-povs-*.sh` can classify every run identically and `summarise-analysis.py`
can fold the reports into `reviewed.csv`.

Read this before creating or editing any `Main.java` / `main.py` / `main.js`. The templates at the
end are the source of truth — copy one and fill in only `generate()` and `consume()`.

Related docs: `provenance-defs.md` (stamping), `classification.md` (categories), `paper/pinning.md`
(memory limits), `filters.md` (library input guards).


## 1. The model

A PoV realises the **TTT model** (Topology / Traversal / Trigger): a *composite* data structure whose
*traversal* is *triggered* by parsing. The runner drives it with a classic escalation loop:

```
for depth = 1, 2, 3, ... forever:
    input = generate(depth)      # a payload that grows with depth
    consume(input)               # the one library call under test — the Trigger
    log timing for this level
```

- `generate(depth)` — builds the payload for a given escalation level. It is the **discriminator**:
  it must grow along the axis the vulnerability lives on (nesting *depth* for recursion/stack blow-ups,
  *width* / element count for allocation blow-ups) and stay small/cheap so generation never dominates.
  Return `byte[]` / `bytes` / `Buffer` (or a `String`) — whatever `consume()` accepts.
- `consume(input)` — exactly **one** call into the target library (the parse/validate/deserialize
  entry point). Keep it to a single line; nothing else belongs here.

The loop runs until one of the terminal conditions in §2 ends it. There is **no** success exit — a
healthy library simply keeps escalating until the watchdog fires ("timeout"), which is itself a
meaningful (non-vulnerable) verdict.

All error that occur during both generation and consumption are caught and reported, and marked as such. 


## 2. The stdout contract (what the classifier reads)

`run-all-povs-{mvn,pypi,npm}.sh` capture stdout+stderr and classify on **substrings**. Your PoV
MUST emit them exactly. Getting a marker wrong silently mis-classifies the run.

| Verdict | Trigger substring in output | Emitted by |
|---|---|---|
| `stackoverflow` | `java.lang.StackOverflowError` / `RecursionError` / `Maximum call stack size exceeded` | the crash itself (Java/py) or the harness (npm) |
| `out-of-memory` | `java.lang.OutOfMemoryError` / `MemoryError` / `JavaScript heap out of memory` | the runtime |
| `other error (<Type>)` | a line starting `other error: <Type>` (only when **no** level ever consumed cleanly) | `reportEndState` / `_report_end` |
| `timeout` | `timeout reached` | the watchdog |
| `build-fail` | Maven `COMPILATION ERROR` / `BUILD FAILURE` (mvn only) | the toolchain |
| `other` | none of the above | — |

Two more lines the reports rely on:

- `input at level N started` — printed **before** `generate()`/`consume()` (see Invariant A). Proves
  the run reached a level even when that level crashes or hangs with no further output.
- `reached level N` — re-emitted at the very end so it survives the runner's `tail` cap on long
  outputs. The end-state (`reportEndState`/`_report_end`, or the npm watchdog) **always re-emits the
  first caught exception there** — a bounded marker-wrapped stacktrace plus one of:
  - `other error: <Type> (first seen at level N, <phase>)` when no level ever consumed cleanly → drives the `other error` verdict, or
  - `note: <Type> first seen at level N (<phase>); earlier level(s) consumed cleanly` when the PoV succeeded first and the exception only ended escalation → the verdict stays `timeout`/crash but the exception is still visible for review.
  `<phase>` is `generation` or `consumption`.

Always `flush` stdout after every line. Under a stack/heap explosion or a stalled pipe, buffered
lines are lost.


## 3. Hard invariants

These are non-negotiable. The historical bugs they prevent are named.

- **A. Log the level *before* consuming.** Print `input at level N started` and flush *before*
  calling `consume()`. *Bug it prevents:* "not even the first output is logged" — when `consume()`
  throws on every level (e.g. a validator that rejects each payload) and the per-level success line
  (printed only *after* a clean consume) never runs, so the report shows nothing but `timeout
  reached`.

- **B. Every exception reaches the report — bounded, and re-emitted at the end.** Wrap **both**
  `generate()` and `consume()` in the one try, tracking a `phase` (`generation`/`consumption`). On a
  benign per-level exception: (1) record the *first* one — its type, level, phase, and a **bounded**
  ≤30-frame stacktrace; (2) print that bounded marker-wrapped stacktrace once per distinct type; and
  (3) have the end-state (`reportEndState`/`_report_end`/npm watchdog) **re-emit** the recorded
  exception so it survives the runner's `tail` cap. *Two bugs it prevents:* the empty
  `catch (Exception e) { /* keep going */ }` that hides why a PoV produces no output; and the
  *silent-after-success* case (bouncycastle `01-nested-sequence`) where a PoV consumes cleanly for
  thousands of levels, then `consume()` throws near the deadline — an unbounded `printStackTrace()`
  of a deep-recursion trace floods the log and the early block is shredded by the tail cap, so the
  report showed only `input at level N started` lines and mis-read as a plain `timeout`. Bounding +
  end re-emission fixes both. Markers, verbatim:
  `--- other exception stacktrace started here --- ` … `--- other exception stacktrace ends here --- `.
  Never do a full/unbounded `printStackTrace()` — a recursive parser can throw a trace with tens of
  thousands of frames.

- **C. Let the real failures escape.** `StackOverflowError`/`OutOfMemoryError` (Java Errors, not
  Exceptions) and `RecursionError`/`MemoryError` (Python) must **not** be swallowed — re-raise them
  so the runtime crashes and prints the FQN the classifier keys on. In npm, re-`throw` a `RangeError`.

- **D. Bounded, hard-killed runtime.** A watchdog fires at `TTT_TIMEOUT` (default 60s), prints
  `timeout reached` + the end-state, then hard-kills: `Runtime.getRuntime().halt(3)` (Java) /
  `os._exit(3)` (py) / `process.exit(3)` (npm). Use the *hard* variant (`halt`/`_exit`/`exit`), never
  a graceful shutdown — a GC storm or blocked pipe can stall a graceful stop. *Bug it prevents:* runs
  that hang past the deadline (awaiting `worker.terminate()`; printing before `halt()` under OOM).

- **E. Java only: allocation-free kill switch + uncaught handler.** Start a second `killer` thread
  that does nothing but `Runtime.getRuntime().halt(3)` at `TIMEOUT+3s` (it needs no heap, so it dies
  even mid-OOM when the watchdog's own `println` can't allocate). Install
  `Thread.setDefaultUncaughtExceptionHandler` to print `terminal exception: <FQN>` + a bounded stack,
  so the exception name survives the runner's `tail`.

- **F. Reproducible memory.** Heap is pinned so OOM verdicts are machine-independent: Java `-Xmx8g`
  (`TTT_XMX`), Node `--max-old-space-size=8192` + worker `resourceLimits` (`TTT_NODE_MB`), Python
  `ulimit -v` (`TTT_AS_KB`, no-op on macOS). Wired by the run scripts — see `paper/pinning.md`. Do
  not hard-code heap sizes in the PoV.

- **G. One `consume`, honest trigger.** `consume()` contains a single call to the *public* parse
  entry point of the pinned library version — the same call a real user would make. No reflection
  into internals, no test scaffolding.


## 4. Directory layout & provenance

```
experiments/<FORMAT>/<ecosystem>/<library>/
  instances/<NN-slug>/
    provenance.json            # {kind, param, note} — see provenance-defs.md
    pov/
      # mvn:  pom.xml + src/main/java/anon/pov/<pkg>/Main.java
      # pypi: main.py  (+ requirements.txt at the library or instance level)
      # npm:  main.js  (+ package.json at the library level)
  results/ttt-analysis.txt     # for kind=ttt instances
```

Every instance carries a `provenance.json` stamping its origin as `ttt`, `ported`, or `manual`
(see `provenance-defs.md` for `param`/`match`/`note` rules). Stamp it when you create the instance,
not later.

Build hygiene: pin the library to the **latest stable** version; **no test dependencies** and no
test sources (JUnit was removed on purpose — PoVs are `main()` programs run via
`exec:java` / `node` / `python3`).


## 5. Templates

Copy the template for your ecosystem and change only the marked spots. Everything else is the shared
harness and must stay byte-for-byte.

### 5.1 Java (`Main.java`)

```java
package anon.pov.<PKG>;                         // <-- CHANGE

// import the ONE library entry point used by consume()          // <-- CHANGE
import java.nio.charset.StandardCharsets;

/**
 * Standalone runner for the <...> PoV (<groupId:artifactId>). <TTT note>.        // <-- CHANGE
 * Escalates depth from the smallest generated input, consuming each, until one of three failure
 * conditions ends the run: (1) StackOverflowError, (2) OutOfMemoryError -- NOT caught, they crash
 * the JVM; or (3) the {@link #TIMEOUT_MILLIS} deadline -- a watchdog prints "timeout reached".
 * Run: mvn -q compile exec:java
 */
public final class Main {

    public static final long TIMEOUT_MILLIS = 60_000; // one minute

    private Main() {}

    static volatile int curLevel = 0;
    static volatile String errType = null;     // FQN of the FIRST caught exception
    static volatile int errLevel = 0;          // level at which it was first seen
    static volatile String errPhase = null;    // "generation" or "consumption"
    static volatile String errStack = null;    // bounded stacktrace of the first caught exception
    static volatile boolean anySuccess = false;

    // a stacktrace bounded to 30 frames (+ cause head) so a deep-recursion trace can never flood the
    // log or be shredded by run-all-povs' tail cap.
    static String boundedStack(Throwable t) {
        StringBuilder sb = new StringBuilder(String.valueOf(t));
        StackTraceElement[] st = t.getStackTrace();
        int lim = Math.min(st.length, 30);
        for (int i = 0; i < lim; i++) sb.append("\n\tat ").append(st[i]);
        if (st.length > lim) sb.append("\n\t... ").append(st.length - lim).append(" more frame(s)");
        Throwable c = t.getCause();
        if (c != null) sb.append("\nCaused by: ").append(c);
        return sb.toString();
    }

    static void recordError(String phase, int level, Throwable e) {   // remember the FIRST exception
        if (errType == null) { errType = e.getClass().getName(); errLevel = level; errPhase = phase; errStack = boundedStack(e); }
    }

    // re-emitted at the very end so it survives run-all-povs's tail cap: the reached level, the first
    // exception's bounded stacktrace, and a classifier line (`other error:` if nothing consumed
    // cleanly, else `note:`).
    static void reportEndState() {
        System.out.println("reached level " + curLevel);
        if (errType != null) {
            System.out.println("--- other exception stacktrace started here --- ");
            System.out.println("at input level " + errLevel + " (" + errPhase + ")");
            System.out.println(errStack);
            System.out.println("--- other exception stacktrace ends here --- ");
            if (!anySuccess)
                System.out.println("other error: " + errType + " (first seen at level " + errLevel + ", " + errPhase + ")");
            else
                System.out.println("note: " + errType + " first seen at level " + errLevel + " (" + errPhase + "); earlier level(s) consumed cleanly");
        }
        System.out.flush();
    }

    public static void main(String[] args) {
        // allocation-free hard kill: dies at TIMEOUT+3s even if the watchdog's println can't allocate
        Thread killer = new Thread(() -> {
            try { Thread.sleep(TIMEOUT_MILLIS + 3_000L); } catch (InterruptedException e) { return; }
            Runtime.getRuntime().halt(3);
        }, "killer");
        killer.setDaemon(true); killer.start();

        Thread watchdog = new Thread(() -> {
            try { Thread.sleep(TIMEOUT_MILLIS); } catch (InterruptedException e) { return; }
            System.out.println("timeout reached"); reportEndState();
            System.out.flush();
            Runtime.getRuntime().halt(3);
        }, "timeout");
        watchdog.setDaemon(true); watchdog.start();

        // print the FQN (+ bounded stack) of an uncaught SOF/OOM so it survives the tail cap
        Thread.setDefaultUncaughtExceptionHandler((thr, t) -> {
            System.out.println("terminal exception: " + t.getClass().getName());
            System.out.println(boundedStack(t));
            System.out.flush();
        });

        java.util.Set<String> reportedExceptions = new java.util.HashSet<>();
        for (int depth = 1; ; depth++) {
            curLevel = depth;
            System.out.printf("input at level %,d started%n", depth); System.out.flush();   // INVARIANT A
            String phase = "generation";
            try {                                                                            // INVARIANT B
                long beforeGeneration = System.nanoTime();
                byte[] input = generate(depth);
                long afterGeneration = System.nanoTime();
                phase = "consumption";
                consume(input);
                anySuccess = true;
                long afterConsumption = System.nanoTime();
                System.out.printf("input at level %,d is %,d bytes, generated in %,dms and consumed in %,dms%n",
                        depth, input.length,
                        (afterGeneration - beforeGeneration) / 1000,
                        (afterConsumption - afterGeneration) / 1000);
            } catch (Exception e) {
                recordError(phase, depth, e);
                if (reportedExceptions.add(e.getClass().getName())) {
                    System.out.println("--- other exception stacktrace started here --- ");
                    System.out.println("at input level " + depth + " (" + phase + ")");
                    System.out.println(boundedStack(e));
                    System.out.println("--- other exception stacktrace ends here --- ");
                    System.out.flush();
                }
            }
        }
    }

    // <-- CHANGE: grow with depth along the vulnerable axis; return the payload bytes
    static byte[] generate(int depth) {
        throw new UnsupportedOperationException("implement generate");
    }

    // <-- CHANGE: exactly one call into the library under test
    static void consume(byte[] input) throws Exception {
        throw new UnsupportedOperationException("implement consume");
    }
}
```

`pom.xml`: pin the library to the latest stable version, add the `exec-maven-plugin` with
`<mainClass>anon.pov.<PKG>.Main</mainClass>`, no test scope. (Copy a sibling
instance's `pom.xml` and change the coordinates.)

### 5.2 Python (`main.py`)

```python
#!/usr/bin/env python3
"""PoV — <FORMAT>/pypi/<lib> / <NN-slug>  (<kind>).
<one-line description of the payload>.
Escalates until RecursionError (StackOverflow analog) / MemoryError (OOM analog) / 60s watchdog
("timeout reached"). Per-level output matches the Java/other PoVs.  Run: python3 pov/main.py
"""
import os, sys, threading, time
# import the ONE library used by consume()                                   # <-- CHANGE

TIMEOUT_SECONDS = int(os.environ.get("TTT_TIMEOUT", "60"))

def generate(depth):                                                         # <-- CHANGE
    raise NotImplementedError

def consume(data):                                                          # <-- CHANGE
    raise NotImplementedError

_STATE = {"level": 0, "err": None, "err_level": 0, "err_phase": None, "err_stack": None, "success": False}

def _bounded_stack(e):
    import traceback
    lines = "".join(traceback.format_exception(type(e), e, e.__traceback__)).splitlines()
    if len(lines) > 40:
        lines = lines[:40] + ["\t... ({} more line(s))".format(len(lines) - 40)]
    return "\n".join(lines)

def _record_error(phase, level, e):                                                    # remember the FIRST
    if _STATE["err"] is None:
        _STATE["err"] = type(e).__name__; _STATE["err_level"] = level
        _STATE["err_phase"] = phase; _STATE["err_stack"] = _bounded_stack(e)

def _report_end():                                     # re-emitted at the end -> survives the tail cap
    print("reached level {}".format(_STATE["level"]))
    if _STATE["err"] is not None:
        print("--- other exception stacktrace started here --- ")
        print("at input level {} ({})".format(_STATE["err_level"], _STATE["err_phase"]))
        print(_STATE["err_stack"])
        print("--- other exception stacktrace ends here --- ")
        if not _STATE["success"]:
            print("other error: {} (first seen at level {}, {})".format(_STATE["err"], _STATE["err_level"], _STATE["err_phase"]))
        else:
            print("note: {} first seen at level {} ({}); earlier level(s) consumed cleanly".format(_STATE["err"], _STATE["err_level"], _STATE["err_phase"]))
    sys.stdout.flush()

def _watchdog():
    time.sleep(TIMEOUT_SECONDS); print("timeout reached"); _report_end(); sys.stdout.flush(); os._exit(3)

def main():
    threading.Thread(target=_watchdog, name="timeout", daemon=True).start()
    reported = set()
    depth = 1
    while True:
        _STATE["level"] = depth
        print("input at level {} started".format(depth)); sys.stdout.flush()              # INVARIANT A
        phase = "generation"
        try:                                                                              # INVARIANT B
            t0 = time.perf_counter_ns(); data = generate(depth); t1 = time.perf_counter_ns()
            phase = "consumption"
            consume(data); t2 = time.perf_counter_ns()
            _STATE["success"] = True
            print("input at level {:,} is {:,} bytes, generated in {:,}ms and consumed in {:,}ms".format(
                depth, len(data), (t1 - t0) // 1000, (t2 - t1) // 1000)); sys.stdout.flush()
        except (RecursionError, MemoryError):                                             # INVARIANT C
            raise
        except Exception as e:
            _record_error(phase, depth, e)
            if type(e).__name__ not in reported:
                reported.add(type(e).__name__)
                print("--- other exception stacktrace started here --- ")
                print("at input level {} ({})".format(depth, phase))
                print(_bounded_stack(e))
                print("--- other exception stacktrace ends here --- ")
                sys.stdout.flush()
        depth += 1

if __name__ == "__main__":
    main()
```

### 5.3 JavaScript (`main.js`)

The whole harness (worker thread + main-thread watchdog + hard `process.exit(3)`) lives in the shared
`npm/pov-runner.js`. A PoV is thin: implement `generate`/`consume` and hand them to `run()`.

```javascript
'use strict';
// PoV — <FORMAT>/npm/<lib> / <NN-slug>  (<kind>). Uses the shared harness (npm/pov-runner.js).
const path = require('path'), fs = require('fs');
function findRunner(d) { while (d !== path.dirname(d)) { const p = path.join(d, 'npm', 'pov-runner.js'); if (fs.existsSync(p)) return p; d = path.dirname(d); } throw new Error('npm/pov-runner.js not found'); }
const { run } = require(findRunner(__dirname));
const { <entry> } = require('<lib>');                                        // <-- CHANGE

const generate = d => { /* grow with d */ return Buffer.from(/* ... */); }; // <-- CHANGE
function consume(data) { return <entry>(data.toString()); }                 // <-- CHANGE (may return a Promise)

run({ generate, consume });
```

Notes: a synchronous `consume` that throws `RangeError` is the stack-overflow signal; an async
`consume` may `return` a Promise and the harness `await`s it. Do **not** re-implement the watchdog
here — it must stay on the main thread. The shared runner already wraps both `generate` and
`consume`, bounds the stacktrace, relays the first exception to the main thread, and re-emits it at
the deadline (`other error:`/`note:`) — so a thin PoV inherits Invariant B for free. `package.json`
at the library level lists the dependency.


## 6. Pre-flight checklist

Before committing a new or edited PoV, confirm:

- [ ] Prints `input at level N started` **before** `consume()`, with a flush (Invariant A).
- [ ] Both `generate()` and `consume()` are inside the one try (phase-tagged); the first exception is captured with a **bounded** stacktrace and **re-emitted at the end** (`other error:`/`note:`) — never a full `printStackTrace()`, never an empty catch (Invariant B).
- [ ] SOF/OOM (`RecursionError`/`MemoryError`/`RangeError`) are re-raised, not swallowed (Invariant C).
- [ ] Watchdog hard-kills with `halt(3)`/`os._exit(3)`/`process.exit(3)` (Invariant D).
- [ ] Java: `killer` thread + `setDefaultUncaughtExceptionHandler` + `reportEndState` present (Invariant E).
- [ ] No hard-coded heap size; relies on the run-script pinning (Invariant F).
- [ ] `consume()` is a single public library call against the pinned latest version; no tests/JUnit (Invariant G).
- [ ] `provenance.json` present and correct (`kind`/`param`/`note`).
- [ ] `generate()` grows along the intended axis and returns bytes/str/Buffer.

Detect the two most common regressions across the tree with:

```bash
# Java PoVs with an EMPTY catch (Invariant B violation)
grep -rlzoP 'catch \(Exception e\) \{\s*//[^\n]*\n\s*\}' \
  $(find experiments -path '*/mvn/*/pov/src/main/java' -type f -name Main.java)

# Java PoVs missing the pre-consume "started" line (Invariant A violation)
for f in $(find experiments -path '*/mvn/*/pov/src/main/java' -type f -name Main.java); do
  grep -q 'started%n' "$f" || echo "MISSING started-line: $f"
done
```

A PoV that reports only `timeout reached` with no `input at level ...` lines is the classic symptom
of an Invariant A/B violation — fix the harness, not the payload.

