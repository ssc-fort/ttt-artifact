#!/usr/bin/env bash
#
# run-all-povs-pypi.sh — run the standalone PoV of every pypi (Python) experiment instance
# (experiments/<format>/pypi/<pkg>/instances/<id>/pov/main.py), writing one markdown report per PoV to
# outputs/pypi/<package>--<instance>.md. Classifies each run as
#   stackoverflow | out-of-memory | other error (<Type>) | timeout | other
# Needs python3. A per-package venv is created once and the pinned dependency installed (idempotently),
# unless --no-venv is given. Skips gracefully (exit 0) if python3 is absent.
#
# Usage:  ./run-all-povs-pypi.sh [filter-substring] [--force] [--no-venv]   (FORCE=1 also works)
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_PYPI="$HERE/outputs/pypi"
CAP_LINES=6000

if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER=""; FORCE="${FORCE:-}"; NOVENV=""
for arg in "$@"; do
    case "$arg" in
        --force|-f) FORCE=1 ;;
        --no-venv)  NOVENV=1 ;;
        *)          [ -z "$FILTER" ] && FILTER="$arg" ;;
    esac
done

if ! command -v python3 >/dev/null 2>&1; then
    echo "run-all-povs-pypi.sh: SKIPPED — python3 not on PATH."
    exit 0
fi
mkdir -p "$OUT_PYPI"

total=0; skipped=0; crashed=0; timedout=0; other=0; othererr=0
declare -a SUMMARY=()

run_python_pov() {
    local pov="$1" rel="$2"
    local pkgdir lib instance md ts result run_out run_rc escalation event PY errtype
    pkgdir="$pov"; while [ ! -f "$pkgdir/requirements.txt" ] && [ "$pkgdir" != "/" ]; do pkgdir="$(dirname "$pkgdir")"; done
    lib="$(basename "$pkgdir")"
    instance="$(basename "$(dirname "$pov")")"
    md="$OUT_PYPI/${lib}--${instance}.md"
    ts="$(date '+%Y-%m-%dT%H:%M:%S%z')"

    if [ -f "$md" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (cached; --force to re-run)"; skipped=$((skipped+1)); SUMMARY+=("skipped       $rel"); return; fi

    PY="python3"
    if [ -z "$NOVENV" ] && [ -f "$pkgdir/requirements.txt" ]; then
        # Rebuild a venv that can't actually run its python -- e.g. one created on a different
        # OS/Python (the sandbox is Linux/py3.10, the workstation macOS/py3.14). Such a stale
        # cross-platform .venv otherwise lingers with a .reqs-ok sentinel and every run fails with
        # ModuleNotFoundError. `python -c pass` is the portable "is this venv usable here?" probe.
        if [ -d "$pkgdir/.venv" ] && ! "$pkgdir/.venv/bin/python" -c "pass" >/dev/null 2>&1; then
            rm -rf "$pkgdir/.venv"
        fi
        [ -x "$pkgdir/.venv/bin/python" ] || python3 -m venv "$pkgdir/.venv" >/dev/null 2>&1 || true
        # (Re)install requirements unless a prior successful install left the sentinel. This recovers
        # venvs whose earlier install failed -- otherwise they stay broken forever (ModuleNotFoundError).
        if [ -x "$pkgdir/.venv/bin/python" ] && [ ! -f "$pkgdir/.venv/.reqs-ok" ]; then
            "$pkgdir/.venv/bin/pip" install -q --disable-pip-version-check -r "$pkgdir/requirements.txt" >/dev/null 2>&1 \
                && touch "$pkgdir/.venv/.reqs-ok"
        fi
        [ -x "$pkgdir/.venv/bin/python" ] && PY="$pkgdir/.venv/bin/python"
    fi

    # Best-effort memory pin: RLIMIT_AS via `ulimit -v` in KB (default 8 GiB; override TTT_AS_KB).
    # Caps *virtual* address space -> MemoryError on exhaustion. Enforced on Linux; macOS/Darwin
    # IGNORES RLIMIT_AS, so on a Mac this is a no-op (use Linux or `docker run --memory 8g` for a hard
    # Python cap). Do not set below ~1 GiB or the interpreter may fail to start. See paper/pinning.md.
    run_out="$( ( ulimit -v "${TTT_AS_KB:-8388608}" 2>/dev/null || true; "$PY" "$pov/main.py" ) 2>&1 | tail -n "$CAP_LINES")"; run_rc=${PIPESTATUS[0]}
    if   grep -q "RecursionError" <<<"$run_out";  then result="stackoverflow"; crashed=$((crashed+1));   SUMMARY+=("stackoverflow $rel")
    elif grep -q "MemoryError" <<<"$run_out";     then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel")
    elif grep -q "^other error:" <<<"$run_out";   then errtype="$(printf '%s\n' "$run_out" | grep -m1 '^other error:' | sed -E 's/^other error: ([^ ]+).*/\1/')"; result="other error ($errtype)"; othererr=$((othererr+1)); SUMMARY+=("other-error   $rel ($errtype)")
    elif grep -q "timeout reached" <<<"$run_out"; then result="timeout";       timedout=$((timedout+1)); SUMMARY+=("timeout       $rel")
    else                                                   result="other (rc=$run_rc)"; other=$((other+1)); SUMMARY+=("other         $rel")
    fi
    escalation="$(printf '%s\n' "$run_out" | grep '^input at level' | tail -n 12)"
    # LAST marker-wrapped exception block (_report_end re-emits the first exception, bounded, at the
    # very end -> survives the tail cap) + the classifier/review line.
    excblock="$(printf '%s\n' "$run_out" | awk '
        /--- other exception stacktrace started here ---/ {cur=$0 ORS; g=1; next}
        g {cur=cur $0 ORS}
        /--- other exception stacktrace ends here ---/ {last=cur; g=0}
        END {printf "%s", last}')"
    endline="$(printf '%s\n' "$run_out" | grep -m1 -E '^(other error:|note:)')"
    case "$result" in
        timeout)        crash="$(printf '%s\n' "$run_out" | grep -m1 'timeout reached'; printf '%s\n' "$run_out" | grep -m1 '^reached level')" ;;
        # Python prints the stack oldest-call-first, so the BOTTOM of the traceback holds the innermost
        # frames and the error line -- the same view run-all-povs-mvn.sh gets from the top of a Java
        # trace. Tail-anchored: last 26 lines (41 for OOM, as in mvn), escalation lines dropped so the
        # budget is spent on frames. Needs no anchor, so it also survives a traceback beyond CAP_LINES.
        stackoverflow)  crash="$(printf '%s\n' "$run_out" | grep -v '^input at level' | tail -n 26)"
                        [ -n "$crash" ] && crash="$(printf '\t... (earlier stack frames truncated)\n%s\n' "$crash")" ;;
        out-of-memory)  crash="$(printf '%s\n' "$run_out" | grep -v '^input at level' | tail -n 41)"
                        [ -n "$crash" ] && crash="$(printf '\t... (truncated)\n%s\n' "$crash")" ;;
        *)              crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
    esac
    { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: python (\`$PY\`)"; echo; echo "## trace"; echo; echo '```'
      [ -n "$escalation" ] && { printf '%s\n' "$escalation"; echo "..."; }
      [ -n "$crash" ]      && printf '%s\n' "$crash"
      [ -n "$excblock" ]   && printf '%s\n' "$excblock"
      [ -n "$endline" ]    && printf '%s\n' "$endline"
      echo '```'; } > "$md"
    echo "result: $result   (report: $md)"
}

POVS=()
while IFS= read -r line; do POVS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/pypi/*/instances/*/pov/main.py' | sort)

for f in "${POVS[@]}"; do
    pov="$(dirname "$f")"; rel="${pov#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "PoV (pypi): $rel"; echo "----------------------------------------------------------------------"
    run_python_pov "$pov" "$rel"
done

echo
echo "======================================================================"
echo "SUMMARY pypi ($total PoVs; timeout=$timedout crash=$crashed other-error=$othererr other=$other skipped=$skipped)"
echo "reports in: $OUT_PYPI"
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
