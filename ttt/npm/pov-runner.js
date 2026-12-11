'use strict';
// Shared PoV harness for the NPM spike — the Node analog of the Java Main / Python main.py runner.
//
// Node is single-threaded: a blocking *synchronous* consume() (a deep recursion or a hot loop)
// cannot be interrupted by a setTimeout in the same thread. So the escalating generate/consume loop
// runs in a **worker thread**, and the main thread is the watchdog: after TTT_TIMEOUT seconds it
// prints "timeout reached" and terminates the worker.
//
// Failure modes (mirroring the Java/Python harness):
//   - RangeError "Maximum call stack size exceeded"  -> stack-overflow analog (propagates -> worker crash)
//   - "JavaScript heap out of memory" (V8 FATAL)     -> out-of-memory analog (process aborts)
//   - watchdog deadline                              -> "timeout reached"
// A downstream runner classifies on those strings, exactly like run-all-povs.sh does for mvn/pypi.
const { Worker, isMainThread, parentPort } = require('worker_threads');
const path = require('path');
const fs = require('fs');

const TIMEOUT_MS = (parseInt(process.env.TTT_TIMEOUT || '60', 10)) * 1000;

// Write synchronously to fd 1. A worker's console.log is delivered async via a MessagePort and is
// therefore LOST while the worker is stuck in a hot synchronous loop (the event loop never ticks);
// fs.writeSync bypasses that and reaches the process stdout immediately.
function say(s) { fs.writeSync(1, s + '\n'); }

function sizeOf(d) {
  return (Buffer.isBuffer(d) || typeof d === 'string') ? Buffer.byteLength(d) : 0;
}

function run(opts) {
  const { generate, consume } = opts;
  if (isMainThread) {
    const entry = path.resolve(process.argv[1]);      // the pov/main.js that require()d us
    // Pin the worker stack to ~1 MB so its recursion limit matches a normal `node script.js`
    // process (worker threads otherwise get a much larger default stack, hiding stack-overflows).
    // Pin the V8 old-space too, so out-of-memory verdicts are reproducible across machines regardless
    // of physical RAM (default 8192 MB; override with TTT_NODE_MB). The escalating consume() runs in
    // this worker, so bounding it here (not just via the process --max-old-space-size) is what makes
    // "JavaScript heap out of memory" fire at a fixed threshold.
    const maxOldMb = parseInt(process.env.TTT_NODE_MB || '8192', 10);
    const w = new Worker(entry, { env: process.env,
      resourceLimits: { stackSizeMb: 1, maxOldGenerationSizeMb: maxOldMb } });
    // The worker relays its first caught exception (and whether any level ever consumed cleanly) so
    // the main-thread watchdog can re-emit it at the deadline — where it always survives the runner's
    // tail cap, exactly like reportEndState()/_report_end() do for mvn/pypi.
    let firstErr = null, anySuccess = false;
    w.on('message', (m) => {
      if (m && m.type === 'success') anySuccess = true;
      else if (m && m.type === 'firsterr' && !firstErr) firstErr = m.err;
    });
    const timer = setTimeout(() => {
      say('timeout reached');
      if (firstErr) {
        say('--- other exception stacktrace started here --- ');
        say('at input level ' + firstErr.level + ' (' + firstErr.phase + ')');
        say(firstErr.stack);
        say('--- other exception stacktrace ends here --- ');
        if (!anySuccess) say('other error: ' + firstErr.name + ' (first seen at level ' + firstErr.level + ', ' + firstErr.phase + ')');
        else say('note: ' + firstErr.name + ' first seen at level ' + firstErr.level + ' (' + firstErr.phase + '); earlier level(s) consumed cleanly');
      }
      // Hard, unconditional kill. process.exit() tears down the whole process (main thread + worker)
      // immediately, so termination NEVER depends on w.terminate()'s promise resolving. Under a
      // memory/GC explosion or an unhandled-rejection storm in the worker (e.g. jsonld's async
      // recursion rejecting thousands of in-flight promises at the stack-overflow depth),
      // w.terminate() can stall indefinitely — awaiting it (the old `.finally(exit)`) hung the run
      // past the deadline. terminate() is still called best-effort, but we do not wait on it.
      try { w.terminate(); } catch (_) { /* ignore */ }
      process.exit(3);
    }, TIMEOUT_MS);
    w.on('exit', (code) => { clearTimeout(timer); process.exit(code); });
  } else {
    // The worker loop is async so it can `await` a consume() that returns a Promise (e.g. jsonld's
    // expand, pdf.js getDocument). A *synchronous* consume() still works unchanged: it throws before
    // returning, so the RangeError is caught synchronously here exactly as before. Awaiting a
    // non-thenable is a no-op. The watchdog runs on the MAIN thread, so it can still terminate the
    // worker even while it is stuck in a synchronous hot loop that never yields to the event loop.
    (async () => {
      let depth = 1;
      const reported = new Set();
      let firstErr = null, anySuccess = false;
      const boundedStack = (e) => (e && e.stack) ? String(e.stack).split('\n').slice(0, 30).join('\n') : String(e);
      try {
        for (;;) {
          // Invariant A: log the level BEFORE consuming, so the first output always survives even
          // when this level crashes or hangs with no further output.
          say(`input at level ${depth} started`);
          let phase = 'generation';
          try {
            const t0 = process.hrtime.bigint();
            const data = generate(depth);
            const t1 = process.hrtime.bigint();
            phase = 'consumption';
            const r = consume(data);
            if (r && typeof r.then === 'function') await r;   // async parsers (jsonld, pdf.js, ...)
            const t2 = process.hrtime.bigint();
            if (!anySuccess) { anySuccess = true; parentPort.postMessage({ type: 'success' }); }
            say(`input at level ${depth} is ${sizeOf(data)} bytes, ` +
              `generated in ${Number((t1 - t0) / 1000n)}ms and consumed in ${Number((t2 - t1) / 1000n)}ms`);
          } catch (e) {
            if (e instanceof RangeError) throw e;   // stack-overflow analog -> not caught here -> crash
            // Invariant B: benign per-depth exception in generation OR consumption -> keep escalating,
            // but capture the first one (relayed to the watchdog) and print a BOUNDED stacktrace once
            // per distinct type (marker-wrapped, tagged with the level) instead of swallowing it.
            const nm = (e && e.constructor && e.constructor.name) || String(e);
            const stack = boundedStack(e);
            if (!firstErr) { firstErr = { name: nm, phase, level: depth, stack }; parentPort.postMessage({ type: 'firsterr', err: firstErr }); }
            if (!reported.has(nm)) {
              reported.add(nm);
              say('--- other exception stacktrace started here --- ');
              say('at input level ' + depth + ' (' + phase + ')');
              say(stack);
              say('--- other exception stacktrace ends here --- ');
            }
          }
          depth++;
        }
      } catch (e) {
        // RangeError "Maximum call stack size exceeded" (or any uncaught throwable): report + crash.
        say(boundedStack(e));
        process.exit(1);
      }
    })();
  }
}

module.exports = { run };
