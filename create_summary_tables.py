#!/usr/bin/env python3
"""create_summary_tables.py — render markdown summary tables into results/.

Produces:
  results/classification.md   counts of PoVs per (package_manager x reviewed_category) from
                              reviewed.csv, with an `all` row and a `total` column.
  results/provenance.md       counts of instances per (package_manager x provenance kind) from the
                              experiments/**/instances/<name>/provenance.json stamps (kinds ttt /
                              ported / manual, per provenance-defs.md), with an `all` row + `total`.

Run:  python3 create_summary_tables.py [reviewed.csv] [results_dir] [experiments_dir]
"""
import csv
import glob
import json
import os
import sys
from collections import Counter

# package-manager rows, in the requested order (the `all` row is appended below). A package manager
# with no data in a given table is skipped there, so e.g. go appears in provenance.md while it has no
# reviewed.csv rows yet.
PMS = ["mvn", "npm", "pypi", "go"]

# provenance kinds (provenance-defs.md), in the requested column order
PROV_KINDS = ["ttt", "ported", "manual"]

# canonical column order (classification.md, leaf-preferred); any category seen in the CSV but not
# listed here is appended afterwards in sorted order, so the table never silently drops a class.
CANON = [
    "out-of-memory",
    "time-blowout",
    "stackoverflow/shallow", "stackoverflow/medium", "stackoverflow/deep",
    "domain-error",
    "other-error/build", "other-error/linkage", "other-error/other",
    "timeout",
]


def load(path):
    with open(path, newline="", encoding="utf-8") as f:
        return list(csv.DictReader(f))


def ordered_categories(rows):
    present = {r["reviewed_category"] for r in rows if r["reviewed_category"]}
    cols = [c for c in CANON if c in present]
    cols += sorted(present - set(cols))
    return cols


def md_table(headers, rows, aligns):
    """headers: list[str]; rows: list[list[str]]; aligns: list of 'l'|'r' per column."""
    sep = {"l": ":--", "r": "--:"}
    out = ["| " + " | ".join(headers) + " |",
           "|" + "|".join(sep[a] for a in aligns) + "|"]
    for r in rows:
        out.append("| " + " | ".join(str(c) for c in r) + " |")
    return "\n".join(out) + "\n"


def classification_table(rows):
    cats = ordered_categories(rows)
    # counts[pm][cat]
    counts = {pm: Counter() for pm in PMS}
    for r in rows:
        pm, cat = r["package_manager"], r["reviewed_category"]
        if pm in counts and cat:
            counts[pm][cat] += 1

    headers = ["package manager"] + cats + ["total"]
    aligns = ["l"] + ["r"] * (len(cats) + 1)
    body = []
    col_tot = Counter()
    grand = 0
    for pm in [p for p in PMS if counts[p]]:
        row = [pm] + [counts[pm].get(c, 0) for c in cats]
        row.append(sum(counts[pm].values()))
        body.append(row)
        for c in cats:
            col_tot[c] += counts[pm].get(c, 0)
        grand += sum(counts[pm].values())
    body.append(["all"] + [col_tot.get(c, 0) for c in cats] + [grand])

    title = "# PoV classification counts by package manager\n"
    note = ("\n_Counts of rows in `reviewed.csv` by `package_manager` (rows) and `reviewed_category` "
            "(columns). The `all` row and `total` column are aggregates._\n")
    return title + "\n" + md_table(headers, body, aligns) + note


def collect_provenance(expdir):
    """Return counts[pm][kind] over every experiments/**/instances/<name>/provenance.json stamp."""
    counts = {pm: Counter() for pm in PMS}
    extra_kinds, unreadable = set(), []
    for path in glob.glob(os.path.join(expdir, "**", "instances", "**", "provenance.json"), recursive=True):
        parts = path.split(os.sep)
        pm = next((p for p in parts if p in PMS), None)
        if pm is None:
            continue
        try:
            kind = (json.load(open(path, encoding="utf-8")).get("kind") or "").strip()
        except Exception:
            unreadable.append(path)
            continue
        counts[pm][kind] += 1
        if kind not in PROV_KINDS:
            extra_kinds.add(kind)
    return counts, sorted(extra_kinds), unreadable


def provenance_table(expdir):
    counts, extra, unreadable = collect_provenance(expdir)
    kinds = PROV_KINDS + extra                       # never silently drop an unexpected kind
    label = {"manual": "other"}                       # display "manual" stamps under an "other" header
    headers = ["package manager"] + [label.get(k, k) for k in kinds] + ["total"]
    aligns = ["l"] + ["r"] * (len(kinds) + 1)
    body = []
    col_tot = Counter()
    grand = 0
    for pm in [p for p in PMS if counts[p]]:
        row = [pm] + [counts[pm].get(k, 0) for k in kinds]
        row.append(sum(counts[pm].values()))
        body.append(row)
        for k in kinds:
            col_tot[k] += counts[pm].get(k, 0)
        grand += sum(counts[pm].values())
    body.append(["all"] + [col_tot.get(k, 0) for k in kinds] + [grand])

    title = "# PoV provenance counts by package manager\n"
    note = ("\n_Counts of `experiments/**/instances/<name>/provenance.json` stamps by "
            "`package_manager` (rows) and provenance `kind` (columns; see provenance-defs.md). "
            "The `all` row and `total` column are aggregates._\n")
    if extra:
        note += "\n_Note: unexpected kind(s) present and shown as extra column(s): {}._\n".format(", ".join(extra))
    if unreadable:
        note += "\n_Note: {} provenance.json file(s) could not be read._\n".format(len(unreadable))
    return title + "\n" + md_table(headers, body, aligns) + note


def main(argv):
    src = argv[1] if len(argv) > 1 else "reviewed.csv"
    outdir = argv[2] if len(argv) > 2 else "results"
    expdir = argv[3] if len(argv) > 3 else "experiments"
    os.makedirs(outdir, exist_ok=True)

    rows = load(src)
    out1 = os.path.join(outdir, "classification.md")
    with open(out1, "w", encoding="utf-8") as f:
        f.write(classification_table(rows))
    print("wrote {}  ({} rows from {})".format(out1, len(rows), src))

    out2 = os.path.join(outdir, "provenance.md")
    counts, _, _ = collect_provenance(expdir)
    total_prov = sum(sum(c.values()) for c in counts.values())
    with open(out2, "w", encoding="utf-8") as f:
        f.write(provenance_table(expdir))
    print("wrote {}  ({} provenance.json stamps from {})".format(out2, total_prov, expdir))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
