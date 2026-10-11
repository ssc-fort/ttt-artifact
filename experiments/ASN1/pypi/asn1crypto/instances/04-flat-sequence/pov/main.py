#!/usr/bin/env python3

"""Standalone PoV runner (ASN1/pypi/asn1crypto — 04-flat-sequence) — Python port of the Java
experiments/ASN1/mvn/bouncycastle/instances/04-flat-sequence PoV (generate/consume + escalating main only; no tests).

Escalates the input until (1) a RecursionError (Python's StackOverflowError analog), (2) a
MemoryError (OutOfMemoryError analog) -- both propagate uncaught and crash -- or (3) the 60-second
watchdog ("timeout reached"). Per-level output matches the Java PoVs.
Run:  pip install -r ../../../requirements.txt   &&   python3 main.py
"""

import os, sys, threading, time

from asn1crypto import core

TIMEOUT_SECONDS = int(os.environ.get("TTT_TIMEOUT", "60"))

def _dlen(n):
    if n < 0x80: return bytes([n])
    b = []
    while n: b.insert(0, n & 0xff); n >>= 8
    return bytes([0x80 | len(b)]) + bytes(b)

def _wrap(tag, content):
    return bytes([tag]) + _dlen(len(content)) + content

def _nest(tag, depth):
    # O(n) build of `depth` nested {tag}{...NULL...} TLVs (headers computed innermost-out, joined once)
    inner = b"\x05\x00"          # NULL
    headers = []
    length = len(inner)
    for _ in range(max(1, depth)):
        h = bytes([tag]) + _dlen(length)
        headers.append(h); length += len(h)
    return b"".join(reversed(headers)) + inner

def generate(depth):
    n = max(1, depth)
    return _wrap(0x30, b"\x05\x00" * n)   # one SEQUENCE, n NULL children (wide, not deep)

def consume(data):
    core.load(data).native


_STATE = {"level": 0, "err": None, "err_level": 0, "err_phase": None, "err_stack": None, "success": False}


def _bounded_stack(e):
    """The exception's traceback bounded to 40 lines, so a deep-recursion trace can neither flood the
    log nor be shredded by run-all-povs' tail cap."""
    import traceback
    lines = "".join(traceback.format_exception(type(e), e, e.__traceback__)).splitlines()
    if len(lines) > 40:
        lines = lines[:40] + ["\t... ({} more line(s))".format(len(lines) - 40)]
    return "\n".join(lines)


def _record_error(phase, level, e):
    """Remember the FIRST caught exception so _report_end() can always re-emit it."""
    if _STATE["err"] is None:
        _STATE["err"] = type(e).__name__
        _STATE["err_level"] = level
        _STATE["err_phase"] = phase
        _STATE["err_stack"] = _bounded_stack(e)


def _report_end():
    # re-emitted at the very end so it ALWAYS survives run-all-povs' tail cap. Whenever ANY exception
    # occurred it is reported here -- as `other error:` if no level ever consumed cleanly (=> other-
    # error verdict), else as `note:` (verdict stays timeout/crash, but the exception is still shown).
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
        print("input at level {} started".format(depth)); sys.stdout.flush()
        phase = "generation"
        try:
            t0 = time.perf_counter_ns(); data = generate(depth); t1 = time.perf_counter_ns()
            phase = "consumption"
            consume(data); t2 = time.perf_counter_ns()
            _STATE["success"] = True
            print("input at level {:,} is {:,} bytes, generated in {:,}ms and consumed in {:,}ms".format(
                depth, len(data), (t1 - t0) // 1000, (t2 - t1) // 1000)); sys.stdout.flush()
        except (RecursionError, MemoryError):
            raise
        except Exception as e:
            # benign per-depth exception in generation OR consumption: capture the first one and print
            # a BOUNDED traceback once per distinct type (marker-wrapped, tagged with the level).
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
