#!/usr/bin/env bash
# Runs the composite-glyph payloads against sfntly.
#
# sfntly was never published to Maven Central by Google -- the coordinate
# `com.github.googlei18n:sfntly` does not resolve. This script therefore builds
# from the archived upstream source. The only Central artifact carrying the
# `tools` packages (subsetter + GlyphCoverage) is the 2013 third-party republish
# `fr.opensagres.xdocreport.sfntly:sfntly:1.0.0`; set USE_MAVEN=1 to probe that
# instead. Both give identical results on the DAG payloads.
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORK="${WORK:-$HERE/.work}"
mkdir -p "$WORK"

DAG_INPUT="$HERE/../../fontbox/instances/01-composite-glyph-dag/input"
CHAIN_INPUT="$HERE/../input"

if [ "${USE_MAVEN:-0}" = "1" ]; then
    JAR="$WORK/sfntly-xdoc.jar"
    [ -f "$JAR" ] || curl -sL -o "$JAR" \
        "https://repo1.maven.org/maven2/fr/opensagres/xdocreport/sfntly/sfntly/1.0.0/sfntly-1.0.0.jar"
    CP="$WORK/classes:$JAR"
else
    [ -d "$WORK/upstream" ] || git clone --depth 1 -q https://github.com/googlefonts/sfntly.git "$WORK/upstream"
    LIB="$WORK/upstream/java/lib"
    DEPS="$LIB/icu4j-4_8_1_1.jar:$LIB/icu4j-charset-4_8_1_1.jar:$LIB/jcommander-1.27.jar"
    find "$WORK/upstream/java/src" -name '*.java' > "$WORK/srcs.txt"
    javac -nowarn -cp "$DEPS" -d "$WORK/classes" "@$WORK/srcs.txt"
    CP="$WORK/classes:$DEPS"
fi

javac -nowarn -cp "$CP" -d "$WORK/classes" "$HERE/SfntlyProbe.java"

echo "### fan-out payloads (dag_N*_L*) -- the family that breaks fontbox 3.0.8"
java -Xmx2g -cp "$CP" SfntlyProbe "$DAG_INPUT"
echo
echo "### depth payloads (chain_L*) -- linear composite chain, fan-out 1"
java -Xmx2g -cp "$CP" SfntlyProbe "$CHAIN_INPUT"
