#!/usr/bin/env bash
#
# run-all-povs-mvn.sh — build and run the standalone PoV of every mvn (Java) experiment instance
# (experiments/<format>/mvn/<pkg>/instances/<id>/pov/pom.xml), writing one markdown report per PoV to
# outputs/mvn/<library>--<instance>.md. Classifies each run as
#   stackoverflow | out-of-memory | other error (<Type>) | timeout | other | build-fail
# Needs a JDK + Maven with Maven Central. Skips gracefully (exit 0) if mvn/java are absent.
#
# Usage:  ./run-all-povs-mvn.sh [filter-substring] [--force]     (FORCE=1 also works)
#
set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_MVN="$HERE/outputs/mvn"
CAP_LINES=6000

if [ -d "$HERE/experiments" ]; then EXPERIMENTS="$HERE/experiments"; else
    EXPERIMENTS="$HERE"; while [ "$(basename "$EXPERIMENTS")" != "experiments" ] && [ "$EXPERIMENTS" != "/" ]; do EXPERIMENTS="$(dirname "$EXPERIMENTS")"; done
    [ "$(basename "$EXPERIMENTS")" = "experiments" ] || { echo "error: cannot find experiments/ from $HERE" >&2; exit 1; }
fi

FILTER=""; FORCE="${FORCE:-}"
for arg in "$@"; do case "$arg" in --force|-f) FORCE=1 ;; *) [ -z "$FILTER" ] && FILTER="$arg" ;; esac; done

if ! command -v mvn >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "run-all-povs-mvn.sh: SKIPPED — mvn/java not on PATH (needs a JDK + Maven with Maven Central)."
    exit 0
fi
mkdir -p "$OUT_MVN"

lib_label() {
    case "$1" in
        *json-ld*)                       echo "titanium-json-ld" ;;
        *JSONSchema/mvn/erosb*)          echo "everit-json-schema" ;;
        *JSONSchema/mvn/networknt*)      echo "networknt-json-schema-validator" ;;
        *GraphQL/mvn/graphql-java*)      echo "graphql-java" ;;
        *Ion/mvn/ion-java*)              echo "amazon-ion" ;;
        *Kryo/mvn/kryo*)                 echo "kryo" ;;
        *HOCON/mvn/typesafe-config*)     echo "typesafe-config" ;;
        *Templating/mvn/freemarker*)     echo "freemarker" ;;
        *Templating/mvn/velocity*)       echo "velocity" ;;
        *Templating/mvn/handlebars*)     echo "handlebars" ;;
        *EL/mvn/mvel2*)                  echo "mvel2" ;;
        *EL/mvn/spring-expression*)      echo "spring-expression" ;;
        *EL/mvn/commons-jexl3*)          echo "commons-jexl3" ;;
        *EL/mvn/ognl*)                   echo "ognl" ;;
        *Markdown/mvn/commonmark*)       echo "commonmark" ;;
        *Markdown/mvn/flexmark*)         echo "flexmark" ;;
        *ASN1/mvn/bouncycastle*)         echo "bouncycastle" ;;
        *CBOR/mvn/jackson-cbor*)         echo "jackson-dataformat-cbor" ;;
        *CBOR/mvn/jackson-smile*)        echo "jackson-dataformat-smile" ;;
        *XSLT-XPath/mvn/saxon-he*)       echo "saxon-he" ;;
        *ODF/mvn/odfdom*)                echo "odfdom-java" ;;
        *ODF/mvn/sods*)                  echo "sods" ;;
        *ODF/mvn/jodconverter*)          echo "jodconverter" ;;
        *poi*)                           echo "apache-poi" ;;
        *YAML/mvn/snakeyaml*)            echo "snakeyaml" ;;
        *SVG/mvn/batik*)                 echo "batik" ;;
        *PDF/mvn/pdfbox*)                echo "pdfbox" ;;
        *TTF/mvn/fontbox*)               echo "fontbox" ;;
        *MessagePack/mvn/msgpack-core*)  echo "msgpack-core" ;;
        *TOML/mvn/tomlj*)                echo "tomlj" ;;
        *Protobuf/mvn/protobuf-java*)    echo "protobuf-java" ;;
        *Regex/mvn/re2j*)                echo "re2j" ;;
        *)                               echo "unknown-library" ;;
    esac
}

total=0; skipped=0; crashed=0; timedout=0; other=0; othererr=0; buildfail=0
declare -a SUMMARY=()

run_java_pov() {
    local pov="$1" rel="$2"
    local pom="$pov/pom.xml"
    local main_class instance lib md ts result run_out build_out build_rc run_rc cpfile cp escalation event errtype
    main_class="$(grep -oE '<mainClass>[^<]+</mainClass>' "$pom" | sed -E 's#</?mainClass>##g' | head -1)"
    instance="$(basename "$(dirname "$pov")")"
    lib="$(lib_label "$pov")"
    md="$OUT_MVN/${lib}--${instance}.md"
    ts="$(date '+%Y-%m-%dT%H:%M:%S%z')"

    if [ -f "$md" ] && [ -z "$FORCE" ]; then
        echo "result: SKIPPED (cached; --force to re-run)"; skipped=$((skipped+1)); SUMMARY+=("skipped       $rel"); return; fi

    build_out="$(mvn -q -f "$pom" -DskipTests compile 2>&1)"; build_rc=$?
    if [ "$build_rc" -ne 0 ]; then
        result="build-fail"; run_out="$build_out"; buildfail=$((buildfail+1)); SUMMARY+=("build-fail    $rel")
    else
        cpfile="$pov/target/ttt-cp.txt"
        mvn -q -f "$pom" dependency:build-classpath -Dmdep.outputFile="$cpfile" >/dev/null 2>&1
        cp="$pov/target/classes"; [ -f "$cpfile" ] && cp="$cp:$(cat "$cpfile")"
        # Pin the JVM max heap so out-of-memory verdicts are reproducible across machines (the JVM
        # default is 1/4 of physical RAM). Default 8g; override with TTT_XMX (e.g. TTT_XMX=4g).
        run_out="$(java -Xmx"${TTT_XMX:-8g}" -cp "$cp" "$main_class" 2>&1 | tail -n "$CAP_LINES")"; run_rc=${PIPESTATUS[0]}
        if   grep -q "java.lang.StackOverflowError" <<<"$run_out"; then result="stackoverflow"; crashed=$((crashed+1));   SUMMARY+=("stackoverflow $rel")
        elif grep -q "java.lang.OutOfMemoryError" <<<"$run_out";   then result="out-of-memory"; crashed=$((crashed+1));   SUMMARY+=("out-of-memory $rel")
        elif grep -q "^other error:" <<<"$run_out";                then errtype="$(printf '%s\n' "$run_out" | grep -m1 '^other error:' | sed -E 's/^other error: ([^ ]+).*/\1/')"; result="other error ($errtype)"; othererr=$((othererr+1)); SUMMARY+=("other-error   $rel ($errtype)")
        elif grep -q "timeout reached" <<<"$run_out";              then result="timeout";       timedout=$((timedout+1)); SUMMARY+=("timeout       $rel")
        else                                                                result="other (rc=$run_rc)"; other=$((other+1)); SUMMARY+=("other         $rel")
        fi
    fi
    escalation="$(printf '%s\n' "$run_out" | grep '^input at level' | tail -n 12)"
    # The LAST marker-wrapped exception block: the harness's reportEndState re-emits the first caught
    # exception (bounded) at the very end, so this survives the tail cap even for deep-recursion traces.
    excblock="$(printf '%s\n' "$run_out" | awk '
        /--- other exception stacktrace started here ---/ {cur=$0 ORS; g=1; next}
        g {cur=cur $0 ORS}
        /--- other exception stacktrace ends here ---/ {last=cur; g=0}
        END {printf "%s", last}')"
    # the classifier / review line the end-state prints ("other error:" drives other-error; "note:"
    # flags an exception that ended escalation after earlier successes without changing the verdict).
    endline="$(printf '%s\n' "$run_out" | grep -m1 -E '^(other error:|note:)')"
    case "$result" in
        timeout)        crash="$(printf '%s\n' "$run_out" | grep -m1 'timeout reached'; printf '%s\n' "$run_out" | grep -m1 '^reached level')" ;;
        stackoverflow)  crash="$(printf '%s\n' "$run_out" | awk '/java.lang.StackOverflowError/{f=1} f{print;n++} f&&n>=26{print "\t... (stack frames truncated)"; exit}')" ;;
        out-of-memory)  crash="$(printf '%s\n' "$run_out" | awk '/java.lang.OutOfMemoryError/{f=1} f{print;n++} f&&n>=41{print "\t... (truncated)"; exit}')" ;;
        build-fail)     crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
        *)              crash="$(printf '%s\n' "$run_out" | tail -n 40)" ;;
    esac
    { echo "# $lib — $instance"; echo; echo "- **pov**: \`$rel\`"; echo "- **timestamp**: $ts"; echo "- **result**: $result"; echo "- **runner**: java (\`$main_class\`)"; echo; echo "## trace"; echo; echo '```'
      [ -n "$escalation" ] && { printf '%s\n' "$escalation"; echo "..."; }
      [ -n "$crash" ]      && printf '%s\n' "$crash"
      [ -n "$excblock" ]   && printf '%s\n' "$excblock"
      [ -n "$endline" ]    && printf '%s\n' "$endline"
      echo '```'; } > "$md"
    echo "result: $result   (report: $md)"
}

POVS=()
while IFS= read -r line; do POVS+=("$line"); done < <(find "$EXPERIMENTS" -type f -path '*/mvn/*/instances/*/pov/pom.xml' | sort)

for f in "${POVS[@]}"; do
    pov="$(dirname "$f")"; rel="${pov#"$EXPERIMENTS"/}"
    if [ -n "$FILTER" ] && [[ "$rel" != *"$FILTER"* ]]; then continue; fi
    total=$((total + 1))
    echo; echo "======================================================================"; echo "PoV (mvn): $rel"; echo "----------------------------------------------------------------------"
    run_java_pov "$pov" "$rel"
done

echo
echo "======================================================================"
echo "SUMMARY mvn ($total PoVs; timeout=$timedout crash=$crashed other-error=$othererr build-fail=$buildfail other=$other skipped=$skipped)"
echo "reports in: $OUT_MVN"
echo "----------------------------------------------------------------------"
for line in "${SUMMARY[@]}"; do echo "  $line"; done
echo "======================================================================"
