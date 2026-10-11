#!/usr/bin/env python3

"""Standalone runner for the nested-fragments PoV (graphql-core) — Python port of the Java
experiments/GraphQL/mvn/*/instances/02-nested-fragments PoV (generate/consume + escalating main only; no tests).

Escalates the input depth until (1) a RecursionError (Python's StackOverflowError analog),
(2) a MemoryError (OutOfMemoryError analog) -- both propagate uncaught and crash -- or (3) the
60-second watchdog deadline ("timeout reached"). The per-level output matches the Java PoVs.

Run:  pip install -r ../../../requirements.txt   &&   python3 main.py
"""

import os

import sys

import threading

import time

from graphql import build_schema, parse, validate

TIMEOUT_SECONDS = 60

SCHEMA = build_schema("type Query { a: Query  b: String }")

def generate(depth):
    # generate g(n) for the nested-fragments instance
    n = max(1, depth)
    s = "query{...F%d}" % n + " fragment F0 on Query{b}"
    for k in range(1, n + 1):
        s += " fragment F%d on Query{...F%d ...F%d}" % (k, k - 1, k - 1)
    return s.encode()

def consume(data):
    # run the graphql-core trigger on the generated input
    validate(SCHEMA, parse(data.decode("utf-8")))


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
