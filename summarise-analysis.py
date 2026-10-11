#!/usr/bin/env python3
"""summarise-analysis.py — turn the per-PoV reports in outputs/ into a review CSV.

Reads every `outputs/{mvn,pypi,npm}/*.md` report and writes a CSV with the SAME columns as
reviewed.csv (see reviewed.csv.bak), one row per PoV. Every row starts UNVERIFIED: the
`reviewer`, `timestamp`, and `note` columns are left empty — those are filled in later, by hand,
through review_app.py.

`reviewed_category` is auto-assigned from the report following classification.md (the reviewer then
confirms or overrides it in review_app.py). It is a refinement of the pipeline's `summary_category`
(shared with review_app / build-analysis-summary), preferring the most SPECIFIC leaf category:

  stackoverflow  ->  stackoverflow/shallow  (escalation level reached <= 20)
                     stackoverflow/medium   (21 .. 999)
                     stackoverflow/deep      (>= 1000)
  out-of-memory  ->  out-of-memory
  time-blowout   ->  time-blowout           (super-linear consume growth; same detector as summary)
  timeout        ->  timeout
  domain-error   ->  domain-error           (library / stdlib invalid-state exception rejecting input)
  build-fail     ->  other-error/build
  other          ->  other-error/linkage    (class/module-resolution error in the trace)
                     other-error/other       (otherwise)

The data layer (report discovery, summary_category, file sha256, git commit, CSV columns) is reused
from review_app.py so the two files stay in lock-step.

Run:  python3 summarise-analysis.py               # writes ./reviewed.csv (refuses to clobber a
                                                   # non-empty one; use --force or -o <path>)
      python3 summarise-analysis.py -o unverified.csv
"""
import argparse
import csv
import os
import re
import sys
from collections import Counter

import review_app as R          # discover_records, sha256_of, git_commit_if_uptodate, CSV_FIELDS, ECOS, HERE

# escalation level reached: the biggest N seen in "input at level N" / "reached level N" / "... level N"
_LEVEL_RE = re.compile(r'(?:input at level|reached level|first seen at level|from level)\s+([\d,]+)')

# class / module resolution failures -> other-error/linkage. Matched only in a *terminal* position
# (a `Caused by:` / `terminal exception:` / `Exception in thread` line, or a Python traceback's final
# `Type:` line) so an incidental mention deeper in a stacktrace does not trip it.
_LINKAGE = ("NoClassDefFoundError", "ClassNotFoundException", "NoSuchMethodError", "NoSuchMethodException",
            "NoSuchFieldError", "UnsatisfiedLinkError", "ExceptionInInitializerError", "LinkageError",
            "ModuleNotFoundError", "ImportError")
_LINKAGE_ALT = "|".join(_LINKAGE)
_LINKAGE_TERMINAL = re.compile(
    r'(?:Caused by:|terminal exception:|Exception in thread)[^\n]*(?:' + _LINKAGE_ALT + r')'
    r'|^(?:' + _LINKAGE_ALT + r')\b', re.M)


def _is_linkage(text):
    return bool(_LINKAGE_TERMINAL.search(text))


def _max_level(text):
    lv = [int(m.replace(",", "")) for m in _LEVEL_RE.findall(text)]
    return max(lv) if lv else 1


def _stackoverflow_band(text):
    d = _max_level(text)
    if d <= 20:
        return "stackoverflow/shallow"
    if d >= 1000:
        return "stackoverflow/deep"
    return "stackoverflow/medium"


def reviewed_category(rec):
    """Auto reviewed_category for one report, per classification.md (leaf-preferred)."""
    sc = rec["summary_category"]
    text = rec["text"]
    if sc == "stackoverflow":
        return _stackoverflow_band(text)
    if sc == "out-of-memory":
        return "out-of-memory"
    if sc == "time-blowout":
        return "time-blowout"
    if sc == "timeout":
        return "timeout"
    if sc == "domain-error":
        return "domain-error"
    if sc == "build-fail":
        return "other-error/build"
    if sc == "other":
        return "other-error/linkage" if _is_linkage(text) else "other-error/other"
    return "other-error/other"                        # defensive fallback


# the exception type the harness reported, in priority order: the explicit end-state lines
# (`other error:`/`note:`/`terminal exception:`), else a bare stack-overflow / OOM marker anywhere.
_ERR_LINE = re.compile(r'^(?:other error|note|terminal exception):\s+([A-Za-z_][\w.$]*)', re.M)
_SO_MARKS = ("java.lang.StackOverflowError", "RecursionError", "Maximum call stack size exceeded")
_OOM_MARKS = ("java.lang.OutOfMemoryError", "MemoryError", "JavaScript heap out of memory")


_LINKAGE_FQN = re.compile(r'([\w.$]*(?:' + _LINKAGE_ALT + r'))')
# a bare exception header at the start of a line, e.g. "RangeError: ..." / "java.io.IOException: ..."
_ANY_EXC = re.compile(r'^([\w.$]*(?:Error|Exception)(?:\$\w+)?)\s*:', re.M)


def error_type(rec):
    """The exception type named in the report, or "" when the run named none (e.g. a clean timeout
    or a time-blowout). Written into the note column so reviewers can filter/scan by error type."""
    text = rec["text"]
    m = _ERR_LINE.search(text)
    if m:
        return m.group(1)
    for s in _SO_MARKS + _OOM_MARKS:
        if s in text:
            return s
    if _is_linkage(text):                              # a class/module-resolution error (linkage)
        mm = _LINKAGE_FQN.search(text)
        if mm:
            return mm.group(1)
    mm = _ANY_EXC.search(text)                         # last resort: a bare exception header line
    if mm:
        return mm.group(1)
    return ""


def main(argv):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("-o", "--out", default=os.path.join(R.HERE, "reviewed.csv"),
                    help="output CSV path (default: reviewed.csv)")
    ap.add_argument("--force", action="store_true", help="overwrite the output even if it has data rows")
    a = ap.parse_args(argv[1:])

    if os.path.exists(a.out) and not a.force:
        with open(a.out, encoding="utf-8") as f:
            data_rows = sum(1 for _ in f) - 1
        if data_rows > 0:
            ap.error("{} already has {} data row(s) — refusing to overwrite it (it may hold reviews). "
                     "Use --force or -o <path>.".format(a.out, data_rows))

    recs = R.discover_records()
    rank = {e: i for i, e in enumerate(R.ECOS)}
    recs.sort(key=lambda r: (rank.get(r["package_manager"], 9), r["file"]))

    rows = []
    for r in recs:
        rows.append({
            "package_manager": r["package_manager"],
            "file": r["file"],
            "summary_category": r["summary_category"],
            "reviewed_category": reviewed_category(r),
            "note": error_type(r),                    # the reported exception type, when known
            "reviewer": "",                           # unverified
            "file_sha256": R.sha256_of(r["path"]),
            "git_commit": R.git_commit_if_uptodate(r["path"]),
            "timestamp": "",                          # unverified
        })

    tmp = a.out + ".tmp"
    with open(tmp, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=R.CSV_FIELDS)
        w.writeheader()
        for row in rows:
            w.writerow(row)
    os.replace(tmp, a.out)

    c = Counter(r["reviewed_category"] for r in rows)
    print("wrote {}  ({} unverified PoVs)".format(a.out, len(rows)))
    for k in sorted(c):
        print("  {:24} {}".format(k, c[k]))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
