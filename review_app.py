#!/usr/bin/env python3
"""review_app.py — a tiny desktop UI to manually review the category assigned to each PoV output.

One record per report file in `outputs/{mvn,pypi,npm,go,nuget,rust,php}/*.md`. For each record the app shows the full
report (including the stacktrace, scrollable), the category currently assigned by the analysis
pipeline (computed with the SAME `classify()` used by `build-analysis-summary.py`, so it always
matches `analysis-summary.md`), and lets the reviewer confirm/override that category from a dropdown
and add a free-text note. Reviews are persisted to `reviewed.csv`. The filter bar can show only
unreviewed records (those missing a reviewed category, reviewer, or review timestamp), combined
with a text or regex query. An automatically assigned category alone is not a human review.

reviewed.csv columns:
    package_manager, file, summary_category, reviewed_category, note, reviewer,
    file_sha256, git_commit, timestamp

  * summary_category  — auto category shown to the reviewer (from classify(), == analysis-summary.md)
  * reviewed_category — the category the reviewer confirmed/selected (the manual verdict)
  * file_sha256       — sha256 of the report file's bytes at save time (its "current version")
  * git_commit        — last commit that touched the report IF it is up-to-date (tracked & clean);
                        otherwise "n/a" (dirty/untracked outputs are not stamped with a commit)
  * timestamp         — ISO-8601 local time the review was saved

Run:   python3 review_app.py            # opens the UI
       python3 review_app.py --selftest # headless: load records + csv, print a summary, exit
"""
import os, re, csv, sys, glob, hashlib, getpass, subprocess, importlib.util, datetime

HERE = os.path.dirname(os.path.abspath(__file__))
OUTPUTS = os.path.join(HERE, "outputs")
REVIEWED_CSV = os.path.join(HERE, "reviewed.csv")
ECOS = ["mvn", "pypi", "npm", "go", "nuget", "rust", "php"]  # display / sort order
CSV_FIELDS = ["package_manager", "file", "summary_category", "reviewed_category",
              "note", "reviewer", "file_sha256", "git_commit", "timestamp"]


# --------------------------------------------------------------------------------------------------
# Data layer (no UI — importable / testable headless)
# --------------------------------------------------------------------------------------------------
def _load_summary_module():
    """Import build-analysis-summary.py (hyphenated name) to reuse classify() + STATUS_ORDER."""
    p = os.path.join(HERE, "build-analysis-summary.py")
    spec = importlib.util.spec_from_file_location("build_analysis_summary", p)
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


_BAS = _load_summary_module()
CATEGORIES = list(_BAS.STATUS_ORDER)             # dropdown choices


def discover_records():
    """Return a list of records (dicts) for every outputs/<eco>/*.md report, in (eco, file) order.

    Each record: {package_manager, file, path, text, summary_category, result, issue}.
    Category is computed with build-analysis-summary's classify() on the report's result + trace,
    so it is identical to what analysis-summary.md shows.
    """
    recs = []
    for eco in ECOS:
        for path in sorted(glob.glob(os.path.join(OUTPUTS, eco, "*.md"))):
            text = open(path, encoding="utf-8", errors="ignore").read()
            mpov = re.search(r"\*\*pov\*\*:\s*`([^`]+)`", text)
            mres = re.search(r"\*\*result\*\*:\s*(.+)", text)
            if not mpov or not mres:
                continue
            result = mres.group(1).strip()
            mtrace = re.search(r"```(.*?)```", text, re.S)
            trace = mtrace.group(1) if mtrace else ""
            status, issue = _BAS.classify(result, trace)
            recs.append(dict(package_manager=eco, file=os.path.basename(path), path=path,
                             text=text, summary_category=status, result=result, issue=issue))
    return recs


def sha256_of(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def git_state(path):
    """Classify a file's git state. Returns (state, commit) where state is one of
    'clean' (tracked & no uncommitted changes; commit = last touching hash),
    'dirty' (tracked but modified), 'untracked' (not under version control),
    'no-repo' (not inside a git work tree). commit is 'n/a' unless state == 'clean'."""
    rel = os.path.relpath(path, HERE)
    def git(*args):
        return subprocess.run(["git", "-C", HERE, *args], capture_output=True, text=True)
    try:
        if git("rev-parse", "--is-inside-work-tree").returncode != 0:
            return ("no-repo", "n/a")
        if git("ls-files", "--error-unmatch", "--", rel).returncode != 0:
            return ("untracked", "n/a")
        if git("status", "--porcelain", "--", rel).stdout.strip():
            return ("dirty", "n/a")                        # tracked but modified / not up-to-date
        h = git("log", "-1", "--format=%H", "--", rel).stdout.strip()
        return ("clean", h or "n/a")
    except Exception:
        return ("no-repo", "n/a")


def git_commit_if_uptodate(path):
    """Last commit that touched `path`, but ONLY if the file is up-to-date (tracked & clean);
    otherwise 'n/a' (untracked, modified, or not in a git repo)."""
    return git_state(path)[1]


def load_reviews():
    """Return {(package_manager, file): {csv row}} from reviewed.csv (empty dict if absent).

    Keyed by (package_manager, file) — NOT file alone — because the same report basename can occur in
    more than one ecosystem (e.g. msgpack--01-nested-array.md and msgpack--02-big-length-array.md each
    exist for both pypi and npm). Keying by file alone silently collapses such
    pairs and drops one row on every save."""
    if not os.path.exists(REVIEWED_CSV):
        return {}
    out = {}
    with open(REVIEWED_CSV, newline="", encoding="utf-8") as f:
        for row in csv.DictReader(f):
            out[(row["package_manager"], row["file"])] = row
    return out


def write_reviews(reviews):
    """Rewrite reviewed.csv from {(package_manager, file): row}, sorted by (package_manager, file)."""
    rank = {e: i for i, e in enumerate(ECOS)}
    rows = sorted(reviews.values(),
                  key=lambda r: (rank.get(r.get("package_manager"), 99), r.get("file", "")))
    tmp = REVIEWED_CSV + ".tmp"
    with open(tmp, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=CSV_FIELDS)
        w.writeheader()
        for r in rows:
            w.writerow({k: r.get(k, "") for k in CSV_FIELDS})
    os.replace(tmp, REVIEWED_CSV)


# --------------------------------------------------------------------------------------------------
# Self-test (headless) — verifies the data layer without a display
# --------------------------------------------------------------------------------------------------
def selftest():
    recs = discover_records()
    print(f"outputs dir : {OUTPUTS}")
    print(f"records     : {len(recs)}")
    print(f"categories  : {CATEGORIES}")
    by_eco = {}
    for r in recs:
        by_eco[r["package_manager"]] = by_eco.get(r["package_manager"], 0) + 1
    print(f"by ecosystem: {by_eco}")
    reviews = load_reviews()
    print(f"reviewed.csv: {len(reviews)} existing review(s)"
          + (f" at {REVIEWED_CSV}" if reviews else " (none yet)"))
    if recs:
        r = recs[0]
        print(f"sample      : [{r['package_manager']}] {r['file']} -> {r['summary_category']}")
        print(f"  sha256    : {sha256_of(r['path'])[:16]}...")
        print(f"  git       : {git_commit_if_uptodate(r['path'])}")
    return 0


# --------------------------------------------------------------------------------------------------
# UI layer (Tkinter)
# --------------------------------------------------------------------------------------------------
def run_ui():
    import tkinter as tk
    from tkinter import ttk, messagebox

    records = discover_records()
    if not records:
        print(f"No reviewable reports found under outputs/{{{','.join(ECOS)}}}/*.md — run the PoVs first.")
        return 1
    reviews = load_reviews()

    root = tk.Tk()
    root.title("PoV category review")
    root.geometry("1100x760")

    state = {"i": 0, "filter": ("", False)}           # current index and applied filters
    reviewer_var = tk.StringVar(value=getpass.getuser())
    category_var = tk.StringVar()
    pos_var = tk.StringVar()
    file_var = tk.StringVar()
    summary_var = tk.StringVar()
    status_var = tk.StringVar()
    filter_var = tk.StringVar(value="")
    unreviewed_var = tk.BooleanVar(value=False)
    view = list(records)                                 # the currently-navigable subset (filtered)

    # ---- layout ---------------------------------------------------------------------------------
    top = ttk.Frame(root, padding=(10, 8)); top.pack(fill="x")
    btn_first = ttk.Button(top, text="⏮ First", width=8)
    btn_first.pack(side="left")
    btn_prev = ttk.Button(top, text="◀ Prev", width=8)
    btn_prev.pack(side="left", padx=(4, 0))
    ttk.Label(top, textvariable=pos_var, width=12, anchor="center").pack(side="left", padx=4)
    btn_next = ttk.Button(top, text="Next ▶", width=8)
    btn_next.pack(side="left")
    btn_last = ttk.Button(top, text="Last ⏭", width=8)
    btn_last.pack(side="left", padx=(4, 0))
    ttk.Separator(top, orient="vertical").pack(side="left", fill="y", padx=10)
    ttk.Label(top, textvariable=file_var, font=("TkDefaultFont", 11, "bold")).pack(side="left")
    rv = ttk.Frame(top); rv.pack(side="right", padx=(4, 0))
    ttk.Label(rv, text="Reviewer:").pack(side="left")
    ttk.Entry(rv, textvariable=reviewer_var, width=18).pack(side="left", padx=(4, 0))

    # red banner shown per-record when the output file is not up-to-date in git (see load_index)
    warn_var = tk.StringVar(value="")
    warn_lbl = tk.Label(root, textvariable=warn_var, fg="#c00000", anchor="w", justify="left",
                        font=("TkDefaultFont", 11, "bold"))
    WARN_TEXT = {
        "dirty":     "⚠  This output file has UNCOMMITTED CHANGES — you are reviewing content that is "
                     "not committed to git (git_commit will be recorded as n/a).",
        "untracked": "⚠  This output file is NOT under version control (untracked) — "
                     "git_commit will be recorded as n/a.",
        "no-repo":   "⚠  This folder is not a git repository — no commit can be recorded "
                     "(git_commit = n/a).",
    }

    body = ttk.Panedwindow(root, orient="horizontal"); body.pack(fill="both", expand=True, padx=10, pady=6)

    # left: the report + stacktrace (scrollable, read-only, monospace)
    left = ttk.Labelframe(body, text="Output report (scroll for stacktrace)", padding=6)
    txt = tk.Text(left, wrap="none", font=("Menlo", 11), undo=False)
    ysb = ttk.Scrollbar(left, orient="vertical", command=txt.yview)
    xsb = ttk.Scrollbar(left, orient="horizontal", command=txt.xview)
    txt.configure(yscrollcommand=ysb.set, xscrollcommand=xsb.set)
    txt.grid(row=0, column=0, sticky="nsew"); ysb.grid(row=0, column=1, sticky="ns")
    xsb.grid(row=1, column=0, sticky="ew")
    left.rowconfigure(0, weight=1); left.columnconfigure(0, weight=1)
    body.add(left, weight=3)

    # right: the review controls
    right = ttk.Frame(body, padding=(8, 4)); body.add(right, weight=2)
    ttk.Label(right, text="Assigned by analysis pipeline:").pack(anchor="w")
    ttk.Label(right, textvariable=summary_var, font=("TkDefaultFont", 12, "bold"),
              foreground="#0a58ca").pack(anchor="w", pady=(0, 10))
    ttk.Label(right, text="Reviewed category (confirm / override):").pack(anchor="w")
    catrow = ttk.Frame(right); catrow.pack(anchor="w", fill="x", pady=(0, 12))
    combo = ttk.Combobox(catrow, textvariable=category_var, state="readonly")
    combo.pack(side="left", fill="x", expand=True)
    btn_addcat = ttk.Button(catrow, text="＋ New…", width=8)
    btn_addcat.pack(side="left", padx=(6, 0))
    ttk.Label(right, text="Note:").pack(anchor="w")
    note = tk.Text(right, height=8, wrap="word", font=("TkDefaultFont", 11))
    note.pack(anchor="w", fill="both", expand=False, pady=(0, 12))

    meta = ttk.Labelframe(right, text="Record", padding=6); meta.pack(fill="x", pady=(0, 12))
    meta_var = tk.StringVar()
    ttk.Label(meta, textvariable=meta_var, justify="left", font=("Menlo", 10)).pack(anchor="w")

    btns = ttk.Frame(right); btns.pack(fill="x")
    btn_save = ttk.Button(btns, text="Save", width=12)
    btn_save.pack(side="left")
    btn_savenext = ttk.Button(btns, text="Save & next ▶", width=14)
    btn_savenext.pack(side="left", padx=(8, 0))
    btn_revert = ttk.Button(btns, text="Revert changes", width=16)
    btn_revert.pack(side="left", padx=8)
    btn_exit = ttk.Button(btns, text="Exit", width=10)
    btn_exit.pack(side="right")
    ttk.Label(root, textvariable=status_var, anchor="w",
              relief="sunken", padding=(8, 3)).pack(fill="x", side="bottom")

    # filter bar (bottom of the window, just above the status strip): narrow the navigable set to
    # records matching a plain-text or regex query
    filt = ttk.Frame(root, padding=(10, 4)); filt.pack(fill="x", side="bottom")
    ttk.Label(filt, text="Filter (text or regex):").pack(side="left")
    filt_entry = ttk.Entry(filt, textvariable=filter_var)
    filt_entry.pack(side="left", fill="x", expand=True, padx=6)
    btn_filter = ttk.Button(filt, text="Apply", width=8)
    btn_filter.pack(side="left")
    unreviewed_check = ttk.Checkbutton(filt, text="Show only unreviewed", variable=unreviewed_var)
    unreviewed_check.pack(side="left", padx=(6, 0))
    btn_unfilter = ttk.Button(filt, text="Remove filter", width=14)
    btn_unfilter.pack(side="left", padx=(6, 0))

    # ---- snapshot / dirty tracking --------------------------------------------------------------
    def current_widget_state():
        return (category_var.get(), note.get("1.0", "end-1c"))

    def load_index(i):
        state["i"] = i
        has_record = bool(view)
        for button in (btn_save, btn_revert, btn_addcat):
            button.configure(state="normal" if has_record else "disabled")
        for button, enabled in ((btn_first, has_record and i > 0),
                                (btn_prev, has_record and i > 0),
                                (btn_next, has_record and i < len(view) - 1),
                                (btn_last, has_record and i < len(view) - 1)):
            button.configure(state="normal" if enabled else "disabled")
        btn_savenext.configure(state="normal" if has_record and
                               (state["filter"][1] or i < len(view) - 1) else "disabled")
        combo.configure(state="readonly" if has_record else "disabled")
        note.configure(state="normal")
        if not has_record:
            pos_var.set("0 / 0")
            file_var.set("No matching records")
            summary_var.set("")
            category_var.set("")
            txt.configure(state="normal")
            txt.delete("1.0", "end"); txt.configure(state="disabled")
            note.delete("1.0", "end"); note.configure(state="disabled")
            meta_var.set("No records match the current filters.")
            warn_var.set(""); warn_lbl.pack_forget()
            state["saved"] = current_widget_state()
            return
        r = view[i]
        pos_var.set(f"{i + 1} / {len(view)}")
        file_var.set(f"[{r['package_manager']}]  {r['file']}")
        summary_var.set(r["summary_category"])
        txt.configure(state="normal")
        txt.delete("1.0", "end"); txt.insert("1.0", r["text"]); txt.configure(state="disabled")
        txt.yview_moveto(0.0)
        gstate, _ = git_state(r["path"])                 # warn (in red) if not committed / not tracked
        if gstate != "clean":
            warn_var.set(WARN_TEXT[gstate]); warn_lbl.pack(fill="x", padx=10, pady=(0, 2), before=body)
        else:
            warn_var.set(""); warn_lbl.pack_forget()
        prev = reviews.get((r["package_manager"], r["file"]))
        if prev:                                    # prefill from csv, including reset reviews
            category_var.set((prev.get("reviewed_category") or "").strip() or r["summary_category"])
            note.delete("1.0", "end"); note.insert("1.0", prev.get("note", ""))
            if is_unreviewed(r):
                meta_var.set("not yet reviewed")
            else:
                meta_var.set(f"reviewed by {prev.get('reviewer','?')} at {prev.get('timestamp','?')}\n"
                             f"sha256 {prev.get('file_sha256','')[:16]}…  git {prev.get('git_commit','n/a')}")
        else:                                       # unreviewed -> default dropdown to the auto category
            category_var.set(r["summary_category"])
            note.delete("1.0", "end")
            meta_var.set("not yet reviewed")
        state["saved"] = current_widget_state()
        status_var.set("Loaded. Confirm the category and Save, or navigate.")

    def is_dirty():
        return current_widget_state() != state.get("saved")

    def confirm_discard():
        if not is_dirty():
            return True
        return messagebox.askyesno("Unsaved changes",
                                   "You have unsaved changes on this record.\nDiscard them?")

    # ---- categories (base + any already in the CSV "database" + any added this session) ---------
    session_added = set()

    def all_categories():
        cats = list(CATEGORIES)
        for r in reviews.values():                       # categories already saved in reviewed.csv
            c = (r.get("reviewed_category") or "").strip()
            if c and c not in cats:
                cats.append(c)
        for c in sorted(session_added):                  # added this session (not yet saved)
            if c not in cats:
                cats.append(c)
        return cats

    def refresh_categories():
        combo.configure(values=all_categories())

    def add_category():
        if not view:
            return
        from tkinter import simpledialog
        name = simpledialog.askstring("New category", "Name of the new category:", parent=root)
        if name is None:
            return
        name = name.strip()
        if not name:
            return
        if name in all_categories():
            category_var.set(name)
            status_var.set(f"Category '{name}' already exists — selected.")
            return
        session_added.add(name)
        refresh_categories()
        category_var.set(name)                            # dirties the record -> Save persists it
        status_var.set(f"Added category '{name}'. It becomes permanent once you Save a record with it.")

    # ---- actions --------------------------------------------------------------------------------
    def do_save():
        """Persist the current record. Returns True on success (Save never fails/prompts)."""
        if not view:
            return False
        r = view[state["i"]]
        row = {
            "package_manager": r["package_manager"],
            "file": r["file"],
            "summary_category": r["summary_category"],
            "reviewed_category": category_var.get(),
            "note": note.get("1.0", "end-1c").strip(),
            "reviewer": reviewer_var.get().strip() or getpass.getuser(),
            "file_sha256": sha256_of(r["path"]),
            "git_commit": git_commit_if_uptodate(r["path"]),
            "timestamp": datetime.datetime.now().astimezone().replace(microsecond=0).isoformat(),
        }
        reviews[(r["package_manager"], r["file"])] = row
        write_reviews(reviews)
        state["saved"] = current_widget_state()
        meta_var.set(f"reviewed by {row['reviewer']} at {row['timestamp']}\n"
                     f"sha256 {row['file_sha256'][:16]}…  git {row['git_commit']}")
        status_var.set(f"Saved → {os.path.basename(REVIEWED_CSV)}  ({len(reviews)} reviewed)")
        if state["filter"][1]:
            newview, _ = filtered_records(*state["filter"])
            view[:] = newview
            load_index(min(state["i"], max(0, len(view) - 1)))
            status_var.set(f"Saved — {len(view)} unreviewed records match the current filters.")
        return True

    def do_save_and_next():
        if do_save() and not state["filter"][1]:         # filtered save already selects the next record
            go(+1)

    def do_revert():
        if not is_dirty():
            status_var.set("Nothing to revert.")
            return
        load_index(state["i"])                      # reload resets widgets to last-saved state
        status_var.set("Reverted to last saved state.")

    def go(delta):
        j = state["i"] + delta
        if not (0 <= j < len(view)):
            return
        if not confirm_discard():
            return
        load_index(j)

    def jump(j):
        if not view:
            return
        j = max(0, min(len(view) - 1, j))
        if j == state["i"] or not confirm_discard():
            return
        load_index(j)

    def is_unreviewed(r):
        prev = reviews.get((r["package_manager"], r["file"]))
        return not prev or any(not (prev.get(field) or "").strip()
                               for field in ("reviewed_category", "reviewer", "timestamp"))

    def first_unreviewed():
        """Index (into the current view) of the first record without a complete human review;
        0 if every record in the view is already reviewed."""
        for idx, r in enumerate(view):
            if is_unreviewed(r):
                return idx
        return 0

    def haystack(r):
        """Everything the filter searches for one record — the WHOLE row: the output report fields
        (package manager, file, category, result, issue, full report text incl. stacktrace) AND the
        current reviewed.csv values (reviewed_category, note, reviewer, sha256, git_commit, timestamp).
        Built fresh each time so notes/categories saved this session are searchable immediately."""
        parts = [r["package_manager"], r["file"], r["summary_category"],
                 r.get("result", ""), r.get("issue", ""), r["text"]]
        prev = reviews.get((r["package_manager"], r["file"]))
        if prev:
            parts.extend(str(v) for v in prev.values())
        return "\n".join(p for p in parts if p)

    def filtered_records(q, only_unreviewed):
        try:
            rx = re.compile(q, re.IGNORECASE)
            match = lambda h: rx.search(h) is not None
            mode = "regex"
        except re.error:
            ql = q.lower(); match = lambda h: ql in h.lower(); mode = "text"
        return [r for r in records if (not only_unreviewed or is_unreviewed(r))
                and (not q or match(haystack(r)))], mode

    def apply_filter(*_):
        if not confirm_discard():
            unreviewed_var.set(state["filter"][1])
            return
        q = filter_var.get().strip()
        only_unreviewed = unreviewed_var.get()
        newview, mode = filtered_records(q, only_unreviewed)
        state["filter"] = (q, only_unreviewed)
        view[:] = newview                                # mutate in place (closures share this list)
        load_index(first_unreviewed())
        label = "Unreviewed only" if only_unreviewed else "All records"
        if q:
            label += f" [{mode}] “{q}”"
        status_var.set(f"{label} — {len(view)} of {len(records)} records match.")

    def remove_filter(*_):
        if not confirm_discard():
            return
        filter_var.set("")
        unreviewed_var.set(False)
        state["filter"] = ("", False)
        view[:] = records
        load_index(first_unreviewed())
        status_var.set(f"Filter removed — {len(records)} records.")

    btn_first.configure(command=lambda: jump(0))
    btn_prev.configure(command=lambda: go(-1))
    btn_next.configure(command=lambda: go(+1))
    btn_last.configure(command=lambda: jump(len(view) - 1))
    btn_save.configure(command=do_save)
    btn_savenext.configure(command=do_save_and_next)
    btn_revert.configure(command=do_revert)
    btn_addcat.configure(command=add_category)
    btn_filter.configure(command=apply_filter)
    unreviewed_check.configure(command=apply_filter)
    btn_unfilter.configure(command=remove_filter)
    filt_entry.bind("<Return>", apply_filter)

    def _typing():                                       # don't hijack arrows while editing text
        return isinstance(root.focus_get(), (tk.Entry, tk.Text))
    root.bind("<Control-s>", lambda e: do_save())
    root.bind("<Left>", lambda e: None if _typing() else go(-1))
    root.bind("<Right>", lambda e: None if _typing() else go(+1))
    root.bind("<Home>", lambda e: None if _typing() else jump(0))
    root.bind("<End>", lambda e: None if _typing() else jump(len(view) - 1))

    def on_close():
        if confirm_discard():
            root.destroy()
    root.protocol("WM_DELETE_WINDOW", on_close)
    btn_exit.configure(command=on_close)

    refresh_categories()          # populate dropdown from base + any categories already in the CSV
    load_index(first_unreviewed())  # open on the first not-yet-reviewed record
    root.mainloop()
    return 0


def main(argv):
    if "--selftest" in argv:
        return selftest()
    try:
        return run_ui()
    except ImportError:
        print("Tkinter is not available in this Python. On macOS use the python.org build or "
              "`brew install python-tk`. (Data layer works headless: `python3 review_app.py --selftest`.)")
        return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
