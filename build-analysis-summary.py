#!/usr/bin/env python3
"""Generate analysis-summary.md from the per-PoV reports in outputs/.

Reads every outputs/<eco>/<lib>--<instance>.md report (written by run-all-povs.sh), derives a
human-readable `issue` from each report's `**result**` field (and, for precondition failures, the
exception type + first-seen level from the trace), and writes:

  ## Results    -- one row per PoV: file format | ecosystem | pov report | issue
  ## Summaries  -- counts by ecosystem, and by dataformat x status for mvn and pypi

Run:  python3 build-analysis-summary.py        # writes ./analysis-summary.md
"""
import os, re, glob, collections, datetime, math

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "outputs")
STATUS_ORDER = ["stackoverflow", "out-of-memory", "time-blowout", "timeout",
                "domain-error", "other", "build-fail"]

# A "timeout" whose per-level consumed time grows at least this factor per +1 level (with a clean
# log-linear fit) is a combinatorial *time* explosion ("time-blowout"), not a bounded discriminator.
BLOWOUT_GROWTH = 1.3      # >=1.3x consumed time per level
BLOWOUT_R2 = 0.90         # log(consumed) ~ level must fit this well
BLOWOUT_MINPTS = 4        # need at least this many (level, consumed) samples


def detect_time_blowout(trace):
    """Regress log(consumed_time) on level over the per-level samples in a report's trace.
    Returns (is_blowout, growth_factor_per_level, r2) or None if too few samples."""
    pts = {}
    for m in re.finditer(
            r'input at level ([\d,]+) is [\d,]+ bytes, generated in [\d,]+ms and consumed in ([\d,]+)ms',
            trace):
        lvl = int(m.group(1).replace(",", ""))
        cons = int(m.group(2).replace(",", ""))
        if cons > 0:
            pts[lvl] = cons                      # keep last sample per level
    pts = sorted(pts.items())
    if len(pts) < BLOWOUT_MINPTS:
        return None
    xs = [l for l, _ in pts]
    ys = [math.log(c) for _, c in pts]
    n = len(xs)
    sx, sy = sum(xs), sum(ys)
    sxx = sum(x * x for x in xs)
    sxy = sum(x * y for x, y in zip(xs, ys))
    denom = n * sxx - sx * sx
    if denom == 0:
        return None
    a = (n * sxy - sx * sy) / denom              # slope: ln(consumed) per +1 level
    b = (sy - a * sx) / n
    ybar = sy / n
    ss_tot = sum((y - ybar) ** 2 for y in ys)
    ss_res = sum((y - (a * x + b)) ** 2 for x, y in zip(xs, ys))
    r2 = 1 - ss_res / ss_tot if ss_tot > 0 else 0.0
    growth = math.exp(a)
    return (growth >= BLOWOUT_GROWTH and r2 >= BLOWOUT_R2, growth, r2)


def load():
    """Return list of dicts: {fmt, eco, report, result_raw, status, issue}."""
    recs = []
    for path in sorted(glob.glob(os.path.join(OUT, "mvn", "*.md")) +
                       glob.glob(os.path.join(OUT, "pypi", "*.md")) +
                       glob.glob(os.path.join(OUT, "npm", "*.md")) +
                       glob.glob(os.path.join(OUT, "go", "*.md")) +
                       glob.glob(os.path.join(OUT, "nuget", "*.md"))):
        t = open(path, encoding="utf-8", errors="ignore").read()
        mpov = re.search(r'\*\*pov\*\*:\s*`([^`]+)`', t)
        mres = re.search(r'\*\*result\*\*:\s*(.+)', t)
        if not mpov or not mres:
            continue
        parts = mpov.group(1).split("/")            # <fmt>/<eco>/<lib>/instances/<id>/pov
        fmt, eco = parts[0], parts[1]
        result = mres.group(1).strip()
        report = os.path.basename(path)
        # trace (fenced block) for level extraction
        mtrace = re.search(r'```(.*?)```', t, re.S)
        trace = mtrace.group(1) if mtrace else ""
        status, issue = classify(result, trace)
        recs.append(dict(fmt=fmt, eco=eco, report=report, result=result, status=status, issue=issue))
    return recs


def classify(result, trace):
    """(coarse status for the summary tables, human-readable issue for the Results table)."""
    if result.startswith("other error"):
        m = re.search(r'other error \((.+)\)\s*$', result)
        etype = m.group(1) if m else "?"
        lvl = re.search(r'first seen at level ([\d,]+)', trace)
        lvl = lvl.group(1) if lvl else "1"
        return "domain-error", f"generated input rejected (starting at level {lvl}): {etype}"
    if result.startswith("other"):                                   # other (rc=N)
        # Some "other (rc=N)" runs are really the consumer *rejecting* the input via a bounds/range
        # error that the runner couldn't tag (e.g. a JS RangeError that isn't a stack-overflow, or a
        # Java ArrayIndexOutOfBoundsException). Reclassify those as domain-error; leave genuine
        # setup/dependency failures (NoClassDefFoundError, ClassNotFoundException, ...) as "other".
        PRECOND_SIGNALS = ("ArrayIndexOutOfBoundsException", "IndexOutOfBoundsException",
                           "BufferUnderflowException", "NegativeArraySizeException",
                           "Offset is outside the bounds", "outside the bounds of the DataView")
        if any(sig in trace for sig in PRECOND_SIGNALS):
            m = re.search(r'terminal exception:\s*(\S+)', trace)          # Java uncaught
            if not m:
                m = re.search(r'^\s*([A-Za-z_][\w.]*Error)\b', trace, re.M)  # JS "RangeError: ..."
            etype = m.group(1) if m else "bounds error"
            return "domain-error", f"generated input rejected: {etype}"
        return "other", f"{result} — non-classified exit"
    if result == "stackoverflow":
        return "stackoverflow", "stackoverflow (deep recursion)"
    if result == "out-of-memory":
        return "out-of-memory", "out of memory (combinatorial memory explosion)"
    if result == "timeout":
        r = re.search(r'reached level ([\d,]+)', trace)
        reached = f" (reached level {r.group(1)})" if r else ""
        # If the consumer *rejected* the generated inputs at the depths reached (e.g. a parser hardened
        # with size/token limits throwing per level), the PoV never blows up — it just spins until the
        # watchdog. Surface that so the timeout isn't mistaken for a stalled/complete run.
        mrej = re.search(r'consumer rejected generated inputs; first at level ([\d,]+): (\S+)', trace)
        rej = f"; consumer rejected inputs from level {mrej.group(1)} ({mrej.group(2)})" if mrej else ""
        blow = detect_time_blowout(trace)
        if blow and blow[0]:
            return "time-blowout", f"time-blowout (combinatorial time explosion, ~{blow[1]:.1f}x/level){rej}"
        return "timeout", "timeout" + reached + rej
    if result == "build-fail":
        return "build-fail", "build failure"
    return result, result


def md_escape(s):
    return s.replace("|", "\\|")


def results_table(recs):
    rows = sorted(recs, key=lambda r: (r["fmt"].lower(), r["eco"], r["report"].lower()))
    out = ["| file format | ecosystem | pov report | issue |",
           "| --- | --- | --- | --- |"]
    for r in rows:
        out.append(f"| {r['fmt']} | {r['eco']} | {r['report']} | {md_escape(r['issue'])} |")
    return "\n".join(out)


def by_ecosystem(recs):
    c = collections.Counter((r["eco"], r["status"]) for r in recs)
    out = ["| ecosystem | " + " | ".join(STATUS_ORDER) + " | **total** |",
           "|---|" + "|".join(["---:"] * len(STATUS_ORDER)) + "|---:|"]
    for eco in ("mvn", "pypi", "npm", "go", "nuget"):
        cells = [str(c[(eco, s)] or "") for s in STATUS_ORDER]
        tot = sum(c[(eco, s)] for s in STATUS_ORDER)
        out.append(f"| {eco} | " + " | ".join(cells) + f" | **{tot}** |")
    grand = ["**%d**" % sum(c[(e, s)] for e in ("mvn", "pypi", "npm", "go", "nuget")) for s in STATUS_ORDER]
    out.append("| **total** | " + " | ".join(grand) + f" | **{len(recs)}** |")
    return "\n".join(out)


def by_format(recs, eco):
    sub = [r for r in recs if r["eco"] == eco]
    fmts = sorted({r["fmt"] for r in sub}, key=str.lower)
    c = collections.Counter((r["fmt"], r["status"]) for r in sub)
    out = ["| dataformat | " + " | ".join(STATUS_ORDER) + " | **total** |",
           "|---|" + "|".join(["---:"] * len(STATUS_ORDER)) + "|---:|"]
    coltot = collections.Counter()
    for fmt in fmts:
        cells = [str(c[(fmt, s)] or "") for s in STATUS_ORDER]
        for s in STATUS_ORDER:
            coltot[s] += c[(fmt, s)]
        out.append(f"| {fmt} | " + " | ".join(cells) + f" | **{sum(c[(fmt, s)] for s in STATUS_ORDER)}** |")
    out.append("| **total** | " + " | ".join("**%d**" % coltot[s] for s in STATUS_ORDER) +
               f" | **{len(sub)}** |")
    return "\n".join(out)


def main():
    recs = load()
    nmvn = sum(1 for r in recs if r["eco"] == "mvn")
    npypi = sum(1 for r in recs if r["eco"] == "pypi")
    nnpm = sum(1 for r in recs if r["eco"] == "npm")
    ngo = sum(1 for r in recs if r["eco"] == "go")
    nnuget = sum(1 for r in recs if r["eco"] == "nuget")
    doc = f"""# Analysis Summary

Auto-generated from `outputs/` by `build-analysis-summary.py` on {datetime.date.today().isoformat()}
({len(recs)} PoVs: {nmvn} mvn + {npypi} pypi + {nnpm} npm + {ngo} go + {nnuget} nuget). Do not edit by hand — re-run the script.

## Summaries

Counts by data format, result status and ecosystem.

### By ecosystem

{by_ecosystem(recs)}

### Java / Maven (`mvn`) — by dataformat

{by_format(recs, "mvn")}

### Python / PyPI (`pypi`) — by dataformat

{by_format(recs, "pypi")}

### JavaScript / npm (`npm`) — by dataformat

{by_format(recs, "npm")}

### Go (`go`) — by dataformat

{by_format(recs, "go")}

### .NET / NuGet (`nuget`) — by dataformat

{by_format(recs, "nuget")}

## Results

One row per PoV report in `outputs/`. The `issue` is derived from the report's `**result**` field.

{results_table(recs)}

## Legend

- **stackoverflow** — uncaught StackOverflowError / RecursionError (deep recursion).
- **out of memory** — OutOfMemoryError / MemoryError (combinatorial memory blow-up).
- **time-blowout** — a `timeout` whose per-level *consumed* time grows super-linearly: a regression
  of `log(consumed)` on level fits with growth ≥ 1.3×/level and R² ≥ 0.90 — a combinatorial *time*
  explosion (e.g. the hashset / alias bombs), rather than a bounded discriminator.
- **timeout** — reached the 60s watchdog with no detected super-linear time trend: a bounded/hardened
  discriminator (many cheap levels) or too few samples to judge. `reached level N` is the last level.
  A trailing `consumer rejected inputs from level K (<Type>)` means the consumer threw a (caught) error
  per level at the depths reached — e.g. a parser with size/token limits — so there is no per-level
  consumption line and the run simply spins until the watchdog; it is hardened, not a DoS.
- **domain-error** (runner `other error`) — the generated input was rejected by the consumer; a benign
  exception was caught. The fully-qualified exception type and first-seen level are shown.
- **other** (`other (rc=N)`) — ran to a non-classified exit (e.g. a dependency/setup error, or an
  exception raised in `generate` rather than `consume`).
- **build failure** — the Maven build did not compile.
"""
    with open(os.path.join(HERE, "analysis-summary.md"), "w", encoding="utf-8") as f:
        f.write(doc)
    print(f"wrote analysis-summary.md  ({len(recs)} PoVs)")


if __name__ == "__main__":
    main()
