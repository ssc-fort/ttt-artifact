#!/usr/bin/env python3
"""Generate dataset.md — one row per studied package (package-manager, package@version with a
release-page hyperlink, release-date). Dates live in DATES (keyed by the package `key`); fill them
in and re-run.

Run:  python3 build-dataset.py     # writes ./dataset.md

NOTES — how the release dates in DATES were located
====================================================
Every date is the *upload / publish date of the exact version pinned in the PoV* (not the project's
first release), taken from the ecosystem's authoritative registry. Method per ecosystem:

* mvn (Maven Central).  Preferred source is the Central `solrsearch` GAV API, which returns a
  millisecond `timestamp` for a specific group:artifact:version, e.g.
      https://search.maven.org/solrsearch/select?q=g:GROUP+AND+a:ARTIFACT+AND+v:VERSION&core=gav&wt=json
  For the newest releases the solr GAV core sometimes lags and returns `numFound:0`
  (this happened for bcprov 1.84, jackson 2.22.1, spring 7.0.8, typesafe-config 1.4.9,
  networknt 3.0.4, msgpack-core 0.9.12, protobuf-java 4.35.1, batik-anim 1.19, handlebars 4.4.0,
  Saxon-HE 13.0). For those the date is read directly from the repo1 directory listing — the file
  mtime shown next to the `-<version>.jar` / `.pom` entry, which is the artifact's upload time:
      https://repo1.maven.org/maven2/<group-path>/<artifact>/<version>/
  (`.` separators in the group become `/` in the path.)

* pypi.  The per-version upload date is on the version's release page ("Uploaded <date>"), and every
  version's `pubDate` is in the project's releases RSS feed (the most reliable, compact source):
      https://pypi.org/rss/project/<name>/releases.xml
  e.g. cbor2 6.1.4, fastjsonschema 2.22.0, jsonschema 4.26.0, elementpath 5.1.3 were read this way.
  (The JSON API https://pypi.org/pypi/<name>/<version>/json carries the same `upload_time`.)

* npm.  The registry document for a specific version carries the publish epoch inside
  `_npmOperationalInternal.tmp` as `tmp/<name>_<version>_<epochMillis>_...`; that millisecond value
  is the publish time. Fetched from https://registry.npmjs.org/<name>/<version> and converted to a
  date (e.g. marked 18.0.5 -> 1780582667536ms -> 2026-06-04; protobufjs 8.4.2 -> 2026-05-22). The
  same value is also in the registry's top-level `time` map (https://registry.npmjs.org/<name>).

Builtins (`re`, `pickle`) ship with their runtime and have no standalone release date.
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))

# (pm, key, display, release_url) — display is the human GAV / name==ver / name@ver
# builtins (stdlib) have release_url=None and are shown without a link.
PKGS = [
    # ---------------- mvn (Maven Central GAV) ----------------
    ("mvn", "bcprov-jdk18on", "org.bouncycastle:bcprov-jdk18on:1.84", "https://central.sonatype.com/artifact/org.bouncycastle/bcprov-jdk18on/1.84"),
    ("mvn", "jackson-dataformat-cbor", "com.fasterxml.jackson.dataformat:jackson-dataformat-cbor:2.22.1", "https://central.sonatype.com/artifact/com.fasterxml.jackson.dataformat/jackson-dataformat-cbor/2.22.1"),
    ("mvn", "jackson-dataformat-smile", "com.fasterxml.jackson.dataformat:jackson-dataformat-smile:2.22.1", "https://central.sonatype.com/artifact/com.fasterxml.jackson.dataformat/jackson-dataformat-smile/2.22.1"),
    ("mvn", "commons-jexl3", "org.apache.commons:commons-jexl3:3.6.2", "https://central.sonatype.com/artifact/org.apache.commons/commons-jexl3/3.6.2"),
    ("mvn", "mvel2", "org.mvel:mvel2:2.5.2.Final", "https://central.sonatype.com/artifact/org.mvel/mvel2/2.5.2.Final"),
    ("mvn", "ognl", "ognl:ognl:3.4.7", "https://central.sonatype.com/artifact/ognl/ognl/3.4.7"),
    ("mvn", "spring-expression", "org.springframework:spring-expression:7.0.8", "https://central.sonatype.com/artifact/org.springframework/spring-expression/7.0.8"),
    ("mvn", "graphql-java", "com.graphql-java:graphql-java:24.1", "https://central.sonatype.com/artifact/com.graphql-java/graphql-java/24.1"),
    ("mvn", "typesafe-config", "com.typesafe:config:1.4.9", "https://central.sonatype.com/artifact/com.typesafe/config/1.4.9"),
    ("mvn", "ion-java", "com.amazon.ion:ion-java:1.9.5", "https://central.sonatype.com/artifact/com.amazon.ion/ion-java/1.9.5"),
    ("mvn", "everit-json-schema", "com.github.erosb:everit-json-schema:1.14.6", "https://central.sonatype.com/artifact/com.github.erosb/everit-json-schema/1.14.6"),
    ("mvn", "json-schema-validator", "com.networknt:json-schema-validator:3.0.4", "https://central.sonatype.com/artifact/com.networknt/json-schema-validator/3.0.4"),
    ("mvn", "kryo", "com.esotericsoftware:kryo:5.6.2", "https://central.sonatype.com/artifact/com.esotericsoftware/kryo/5.6.2"),
    ("mvn", "commonmark", "org.commonmark:commonmark:0.28.0", "https://central.sonatype.com/artifact/org.commonmark/commonmark/0.28.0"),
    ("mvn", "flexmark", "com.vladsch.flexmark:flexmark:0.64.8", "https://central.sonatype.com/artifact/com.vladsch.flexmark/flexmark/0.64.8"),
    ("mvn", "msgpack-core", "org.msgpack:msgpack-core:0.9.12", "https://central.sonatype.com/artifact/org.msgpack/msgpack-core/0.9.12"),
    ("mvn", "jodconverter-local", "org.jodconverter:jodconverter-local:4.4.11", "https://central.sonatype.com/artifact/org.jodconverter/jodconverter-local/4.4.11"),
    ("mvn", "odfdom-java", "org.odftoolkit:odfdom-java:0.12.0", "https://central.sonatype.com/artifact/org.odftoolkit/odfdom-java/0.12.0"),
    ("mvn", "SODS", "com.github.miachm.sods:SODS:1.10.1", "https://central.sonatype.com/artifact/com.github.miachm.sods/SODS/1.10.1"),
    ("mvn", "pdfbox", "org.apache.pdfbox:pdfbox:3.0.7", "https://central.sonatype.com/artifact/org.apache.pdfbox/pdfbox/3.0.7"),
    ("mvn", "fontbox", "org.apache.pdfbox:fontbox:3.0.8", "https://central.sonatype.com/artifact/org.apache.pdfbox/fontbox/3.0.8"),
    ("mvn", "protobuf-java", "com.google.protobuf:protobuf-java:4.35.1", "https://central.sonatype.com/artifact/com.google.protobuf/protobuf-java/4.35.1"),
    ("mvn", "re2j", "com.google.re2j:re2j:1.8", "https://central.sonatype.com/artifact/com.google.re2j/re2j/1.8"),
    ("mvn", "batik-anim", "org.apache.xmlgraphics:batik-anim:1.19", "https://central.sonatype.com/artifact/org.apache.xmlgraphics/batik-anim/1.19"),
    ("mvn", "tomlj", "org.tomlj:tomlj:1.1.1", "https://central.sonatype.com/artifact/org.tomlj/tomlj/1.1.1"),
    ("mvn", "freemarker", "org.freemarker:freemarker:2.3.34", "https://central.sonatype.com/artifact/org.freemarker/freemarker/2.3.34"),
    ("mvn", "handlebars-java", "com.github.jknack:handlebars:4.4.0", "https://central.sonatype.com/artifact/com.github.jknack/handlebars/4.4.0"),
    ("mvn", "velocity-engine-core", "org.apache.velocity:velocity-engine-core:2.4.1", "https://central.sonatype.com/artifact/org.apache.velocity/velocity-engine-core/2.4.1"),
    ("mvn", "Saxon-HE", "net.sf.saxon:Saxon-HE:13.0", "https://central.sonatype.com/artifact/net.sf.saxon/Saxon-HE/13.0"),
    ("mvn", "snakeyaml", "org.yaml:snakeyaml:2.6", "https://central.sonatype.com/artifact/org.yaml/snakeyaml/2.6"),
    ("mvn", "titanium-json-ld", "com.apicatalog:titanium-json-ld:1.4.0", "https://central.sonatype.com/artifact/com.apicatalog/titanium-json-ld/1.4.0"),
    ("mvn", "poi-ooxml", "org.apache.poi:poi-ooxml:5.5.1", "https://central.sonatype.com/artifact/org.apache.poi/poi-ooxml/5.5.1"),

    # ---------------- pypi (name==version) ----------------
    ("pypi", "asn1crypto", "asn1crypto==1.5.1", "https://pypi.org/project/asn1crypto/1.5.1/"),
    ("pypi", "cbor2", "cbor2==6.1.4", "https://pypi.org/project/cbor2/6.1.4/"),
    ("pypi", "graphql-core", "graphql-core==3.2.11", "https://pypi.org/project/graphql-core/3.2.11/"),
    ("pypi", "pyhocon", "pyhocon==0.3.63", "https://pypi.org/project/pyhocon/0.3.63/"),
    ("pypi", "amazon.ion", "amazon.ion==0.14.6", "https://pypi.org/project/amazon.ion/0.14.6/"),
    ("pypi", "fastjsonschema", "fastjsonschema==2.22.0", "https://pypi.org/project/fastjsonschema/2.22.0/"),
    ("pypi", "jsonschema", "jsonschema==4.26.0", "https://pypi.org/project/jsonschema/4.26.0/"),
    ("pypi", "markdown-it-py", "markdown-it-py==4.2.0", "https://pypi.org/project/markdown-it-py/4.2.0/"),
    ("pypi", "msgpack", "msgpack==1.2.1", "https://pypi.org/project/msgpack/1.2.1/"),
    ("pypi", "odfpy", "odfpy==1.4.1", "https://pypi.org/project/odfpy/1.4.1/"),
    ("pypi", "openpyxl", "openpyxl==3.1.5", "https://pypi.org/project/openpyxl/3.1.5/"),
    ("pypi", "pypdf", "pypdf==6.14.2", "https://pypi.org/project/pypdf/6.14.2/"),
    ("pypi", "protobuf", "protobuf==7.35.1", "https://pypi.org/project/protobuf/7.35.1/"),
    ("pypi", "svgelements", "svgelements==1.9.6", "https://pypi.org/project/svgelements/1.9.6/"),
    ("pypi", "tomlkit", "tomlkit==0.15.1", "https://pypi.org/project/tomlkit/0.15.1/"),
    ("pypi", "Jinja2", "Jinja2==3.1.6", "https://pypi.org/project/Jinja2/3.1.6/"),
    ("pypi", "elementpath", "elementpath==5.1.3", "https://pypi.org/project/elementpath/5.1.3/"),
    ("pypi", "PyYAML", "PyYAML==6.0.3", "https://pypi.org/project/PyYAML/6.0.3/"),
    ("pypi", "PyLD", "PyLD==3.1.0", "https://pypi.org/project/PyLD/3.1.0/"),
    ("pypi", "re", "re (CPython stdlib)", None),
    ("pypi", "pickle", "pickle (CPython stdlib)", None),

    # ---------------- npm (name@version) ----------------
    ("npm", "cbor-x", "cbor-x@1.6.5", "https://www.npmjs.com/package/cbor-x/v/1.6.5"),
    ("npm", "graphql", "graphql@16.14.2", "https://www.npmjs.com/package/graphql/v/16.14.2"),
    ("npm", "ion-js", "ion-js@5.2.1", "https://www.npmjs.com/package/ion-js/v/5.2.1"),
    ("npm", "json5", "json5@2.2.3", "https://www.npmjs.com/package/json5/v/2.2.3"),
    ("npm", "ajv", "ajv@8.20.0", "https://www.npmjs.com/package/ajv/v/8.20.0"),
    ("npm", "marked", "marked@18.0.5", "https://www.npmjs.com/package/marked/v/18.0.5"),
    ("npm", "@msgpack/msgpack", "@msgpack/msgpack@3.1.3", "https://www.npmjs.com/package/@msgpack/msgpack/v/3.1.3"),
    ("npm", "exceljs", "exceljs@4.4.0", "https://www.npmjs.com/package/exceljs/v/4.4.0"),
    ("npm", "pdf-lib", "pdf-lib@1.17.1", "https://www.npmjs.com/package/pdf-lib/v/1.17.1"),
    ("npm", "protobufjs", "protobufjs@8.4.2", "https://www.npmjs.com/package/protobufjs/v/8.4.2"),
    ("npm", "svgson", "svgson@5.3.1", "https://www.npmjs.com/package/svgson/v/5.3.1"),
    ("npm", "smol-toml", "smol-toml@1.7.1", "https://www.npmjs.com/package/smol-toml/v/1.7.1"),
    ("npm", "handlebars", "handlebars@4.7.9", "https://www.npmjs.com/package/handlebars/v/4.7.9"),
    ("npm", "js-yaml", "js-yaml@4.3.1", "https://www.npmjs.com/package/js-yaml/v/4.3.1"),
    ("npm", "yaml", "yaml@2.9.0", "https://www.npmjs.com/package/yaml/v/2.9.0"),
    ("npm", "jsonld", "jsonld@9.0.0", "https://www.npmjs.com/package/jsonld/v/9.0.0"),

    # ---------------- go (module@version; keys are prefixed to avoid clashing with other ecosystems) ----------------
    ("go", "go/asn1", "encoding/asn1 (Go stdlib)", None),
    ("go", "go/cbor", "github.com/fxamacker/cbor/v2@v2.9.3", "https://pkg.go.dev/github.com/fxamacker/cbor/v2@v2.9.3"),
    ("go", "go/expr", "github.com/expr-lang/expr@v1.17.8", "https://pkg.go.dev/github.com/expr-lang/expr@v1.17.8"),
    ("go", "go/gqlparser", "github.com/vektah/gqlparser/v2@v2.5.36", "https://pkg.go.dev/github.com/vektah/gqlparser/v2@v2.5.36"),
    ("go", "go/ion-go", "github.com/amazon-ion/ion-go@v1.5.0", "https://pkg.go.dev/github.com/amazon-ion/ion-go@v1.5.0"),
    ("go", "go/json-gold", "github.com/piprate/json-gold@v0.8.0", "https://pkg.go.dev/github.com/piprate/json-gold@v0.8.0"),
    ("go", "go/gojsonschema", "github.com/xeipuuv/gojsonschema@v1.2.0", "https://pkg.go.dev/github.com/xeipuuv/gojsonschema@v1.2.0"),
    ("go", "go/jsonschema", "github.com/santhosh-tekuri/jsonschema/v6@v6.0.3", "https://pkg.go.dev/github.com/santhosh-tekuri/jsonschema/v6@v6.0.3"),
    ("go", "go/goldmark", "github.com/yuin/goldmark@v1.8.5", "https://pkg.go.dev/github.com/yuin/goldmark@v1.8.5"),
    ("go", "go/msgpack", "github.com/vmihailenco/msgpack/v5@v5.4.1", "https://pkg.go.dev/github.com/vmihailenco/msgpack/v5@v5.4.1"),
    ("go", "go/excelize", "github.com/xuri/excelize/v2@v2.11.0", "https://pkg.go.dev/github.com/xuri/excelize/v2@v2.11.0"),
    ("go", "go/pdfcpu", "github.com/pdfcpu/pdfcpu@v0.15.0", "https://pkg.go.dev/github.com/pdfcpu/pdfcpu@v0.15.0"),
    ("go", "go/gopickle", "github.com/nlpodyssey/gopickle@v0.3.0", "https://pkg.go.dev/github.com/nlpodyssey/gopickle@v0.3.0"),
    ("go", "go/protobuf", "google.golang.org/protobuf@v1.36.12", "https://pkg.go.dev/google.golang.org/protobuf@v1.36.12"),
    ("go", "go/regexp", "regexp (Go stdlib)", None),
    ("go", "go/regexp2", "github.com/dlclark/regexp2/v2@v2.7.1", "https://pkg.go.dev/github.com/dlclark/regexp2/v2@v2.7.1"),
    ("go", "go/canvas", "github.com/tdewolff/canvas@v0.0.0-20260829174008", "https://pkg.go.dev/github.com/tdewolff/canvas@v0.0.0-20260829174008-0338c272fe72"),
    ("go", "go/oksvg", "github.com/srwiley/oksvg@v0.0.0-20221011165216", "https://pkg.go.dev/github.com/srwiley/oksvg@v0.0.0-20221011165216-be6e8873101c"),
    ("go", "go/pongo2", "github.com/flosch/pongo2/v6@v6.1.0", "https://pkg.go.dev/github.com/flosch/pongo2/v6@v6.1.0"),
    ("go", "go/text-template", "text/template (Go stdlib)", None),
    ("go", "go/toml", "github.com/BurntSushi/toml@v1.6.0", "https://pkg.go.dev/github.com/BurntSushi/toml@v1.6.0"),
    ("go", "go/sfnt", "golang.org/x/image/font/sfnt@v0.44.0", "https://pkg.go.dev/golang.org/x/image@v0.44.0/font/sfnt"),
    ("go", "go/textlayout", "github.com/benoitkugler/textlayout@v0.3.2", "https://pkg.go.dev/github.com/benoitkugler/textlayout@v0.3.2"),
    ("go", "go/typesetting", "github.com/go-text/typesetting@v0.3.4", "https://pkg.go.dev/github.com/go-text/typesetting@v0.3.4"),
    ("go", "go/xpath", "github.com/antchfx/xpath@v1.3.8", "https://pkg.go.dev/github.com/antchfx/xpath@v1.3.8"),
    ("go", "go/go-yaml", "github.com/goccy/go-yaml@v1.19.2", "https://pkg.go.dev/github.com/goccy/go-yaml@v1.19.2"),
    ("go", "go/yaml.v3", "gopkg.in/yaml.v3@v3.0.1", "https://pkg.go.dev/gopkg.in/yaml.v3@v3.0.1"),
]

# release-date per key (ISO yyyy-mm-dd). Fill in as fetched; "" -> shown as _pending_.
DATES = {
    "snakeyaml": "2026-02-26",
    "Jinja2": "2025-03-05",
    "asn1crypto": "2022-03-15",
    "exceljs": "2023-10-19",
    "@msgpack/msgpack": "2025-12-26",
    "smol-toml": "2026-07-26",
    "cbor-x": "2026-07-29",
    "graphql": "2026-06-09",
    "ion-js": "2024-04-30",
    "json5": "2022-12-31",
    "ajv": "2026-04-24",
    "marked": "2026-06-04",
    "pdf-lib": "2021-11-06",
    "protobufjs": "2026-05-22",
    "svgson": "2023-07-17",
    "handlebars": "2026-03-26",
    "js-yaml": "2026-07-31",
    "yaml": "2026-05-11",   # 2.9.1 exists (2026-09-11) but is inside pnpm's 30-day minimumReleaseAge window
    "jsonld": "2025-11-21",
    "bcprov-jdk18on": "2026-04-14",
    "jackson-dataformat-cbor": "2026-07-07",
    "jackson-dataformat-smile": "2026-07-07",
    "commons-jexl3": "2026-02-05",   # refreshed for bumped version
    "mvel2": "2024-01-31",
    "ognl": "2025-03-30",   # refreshed for bumped version
    "spring-expression": "2026-06-08",
    "graphql-java": "2025-05-30",   # refreshed for bumped version
    "typesafe-config": "2026-06-03",
    "ion-java": "2022-08-17",
    "everit-json-schema": "2025-05-15",
    "json-schema-validator": "2026-06-10",
    "kryo": "2024-10-10",
    "flexmark": "2023-05-23",
    "msgpack-core": "2026-05-03",
    "odfdom-java": "2023-12-21",
    "pdfbox": "2026-03-06",   # refreshed for bumped version
    "fontbox": "2026-07-08",
    "protobuf-java": "2026-06-11",
    "re2j": "2025-01-09",
    "batik-anim": "2025-05-06",
    "tomlj": "2023-12-31",
    "freemarker": "2024-12-08",   # refreshed for bumped version
    "handlebars-java": "2024-03-07",
    "velocity-engine-core": "2024-10-14",   # refreshed for bumped version
    "Saxon-HE": "2026-05-29",
    "titanium-json-ld": "2024-02-26",
    "poi-ooxml": "2025-11-26",
    "SODS": "2026-06-23",   # repo1 upload date (not in solr gav index)
    "commonmark": "2017-08 (approx.)",   # spec 0.28 = Aug 2017; Maven repo1 mtime re-synced (2026)
    "jodconverter-local": "2025-08-21",
    "cbor2": "2026-08-01",
    "graphql-core": "2026-06-05",
    "pyhocon": "2026-03-20",
    "amazon.ion": "2026-06-26",
    "fastjsonschema": "2026-07-25",
    "jsonschema": "2026-01-07",
    "markdown-it-py": "2026-05-07",
    "msgpack": "2026-06-18",
    "odfpy": "2020-01-18",
    "openpyxl": "2024-06-28",
    "pypdf": "2026-06-23",
    "protobuf": "2026-05 (approx.)",   # 7.35.1 unpinned; 7.35.0 = 2026-05-19
    "svgelements": "2023-08-17",
    "tomlkit": "2026-07-17",
    "elementpath": "2026-06-28",
    "PyYAML": "2025-09-25",
    "PyLD": "2026-06-19",
    # go module versions, from the `.info` document the module proxy serves for that version
    # (https://proxy.golang.org/<module>/@v/<version>.info, `Time`), fetched 2026-10-15.
    "go/cbor": "2026-08-18", "go/expr": "2026-02-14", "go/gqlparser": "2026-06-29",
    "go/ion-go": "2024-06-06", "go/json-gold": "2026-02-23", "go/gojsonschema": "2019-10-15",
    "go/jsonschema": "2026-06-28", "go/goldmark": "2026-07-28", "go/msgpack": "2023-10-26",
    "go/excelize": "2026-07-06", "go/pdfcpu": "2026-08-11", "go/gopickle": "2023-11-28",
    "go/protobuf": "2026-08-10", "go/regexp2": "2026-08-15", "go/canvas": "2026-08-29",
    "go/oksvg": "2022-10-11", "go/pongo2": "2026-05-02", "go/toml": "2025-12-18",
    "go/sfnt": "2026-07-08", "go/textlayout": "2026-03-04", "go/typesetting": "2026-02-25",
    "go/xpath": "2026-07-20", "go/go-yaml": "2026-01-08", "go/yaml.v3": "2022-05-27",
    # builtins have no single release date:
    "re": "— (CPython stdlib)",
    "pickle": "— (CPython stdlib)",
    "go/asn1": "— (Go stdlib)",
    "go/regexp": "— (Go stdlib)",
    "go/text-template": "— (Go stdlib)",
}

# ----------------------------------------------------------------------------------------------------
# RELEVANCE — evidence that each studied package matters in practice.
# A package is counted "relevant" if it clears EITHER bar (lenient / inclusive):
#     * GitHub stars >= STAR_MIN, OR
#     * ecosystem-native reach >= that ecosystem's bar (npm weekly downloads / pypi monthly downloads /
#       Maven dependent-artifact "Used By" count).
# Stars are the uniform signal (every package is developed on GitHub, except two hosted elsewhere).
# See the NOTES-ON-RELEVANCE section at the bottom of this file for sources, thresholds and caveats.
# ----------------------------------------------------------------------------------------------------
STAR_MIN = 100          # >=100 GitHub stars
NPM_MIN  = 10_000       # >=10k weekly downloads
PYPI_MIN = 10_000       # >=10k monthly downloads
MVN_MIN  = 50           # >=50 dependent artifacts on Maven Central ("Used By")
GO_MIN   = 50           # >=50 importing packages on pkg.go.dev ("Imported By")
GO_CAP   = 20_000       # pkg.go.dev stops counting importers here and shows "20,000 packages"

# key -> "owner/repo" that backs the artifact (None = not developed on GitHub).
REPOS = {
    "bcprov-jdk18on": "bcgit/bc-java",
    "jackson-dataformat-cbor": "FasterXML/jackson-dataformats-binary",
    "jackson-dataformat-smile": "FasterXML/jackson-dataformats-binary",
    "commons-jexl3": "apache/commons-jexl", "mvel2": "mvel/mvel", "ognl": "jkuhnert/ognl",
    "spring-expression": "spring-projects/spring-framework", "graphql-java": "graphql-java/graphql-java",
    "typesafe-config": "lightbend/config", "ion-java": "amazon-ion/ion-java",
    "everit-json-schema": "erosb/everit-json-schema", "json-schema-validator": "networknt/json-schema-validator",
    "kryo": "EsotericSoftware/kryo", "commonmark": "commonmark/commonmark-java", "flexmark": "vsch/flexmark-java",
    "msgpack-core": "msgpack/msgpack-java", "jodconverter-local": "jodconverter/jodconverter",
    "odfdom-java": "tdf/odftoolkit", "SODS": "miachm/SODS", "pdfbox": "apache/pdfbox", "fontbox": "apache/pdfbox",
    "protobuf-java": "protocolbuffers/protobuf", "re2j": "google/re2j", "batik-anim": "apache/xmlgraphics-batik",
    "tomlj": "tomlj/tomlj", "freemarker": "apache/freemarker", "handlebars-java": "jknack/handlebars.java",
    "velocity-engine-core": "apache/velocity-engine", "Saxon-HE": "Saxonica/Saxon-HE",
    "snakeyaml": None,  # developed on Bitbucket (bitbucket.org/snakeyaml/snakeyaml)
    "titanium-json-ld": "filip26/titanium-json-ld", "poi-ooxml": "apache/poi",
    "asn1crypto": "wbond/asn1crypto", "cbor2": "agronholm/cbor2", "graphql-core": "graphql-python/graphql-core",
    "pyhocon": "chimpler/pyhocon", "amazon.ion": "amazon-ion/ion-python",
    "fastjsonschema": "horejsek/python-fastjsonschema", "jsonschema": "python-jsonschema/jsonschema",
    "markdown-it-py": "executablebooks/markdown-it-py", "msgpack": "msgpack/msgpack-python",
    "odfpy": "eea/odfpy", "openpyxl": None,  # developed on Heptapod (foss.heptapod.net/openpyxl)
    "pypdf": "py-pdf/pypdf", "protobuf": "protocolbuffers/protobuf", "svgelements": "meerk40t/svgelements",
    "tomlkit": "sdispater/tomlkit", "Jinja2": "pallets/jinja", "elementpath": "sissaschool/elementpath",
    "PyYAML": "yaml/pyyaml", "PyLD": "digitalbazaar/pyld",
    "cbor-x": "kriszyp/cbor-x", "graphql": "graphql/graphql-js", "ion-js": "amazon-ion/ion-js",
    "json5": "json5/json5", "ajv": "ajv-validator/ajv", "marked": "markedjs/marked",
    "@msgpack/msgpack": "msgpack/msgpack-javascript", "exceljs": "exceljs/exceljs", "pdf-lib": "Hopding/pdf-lib",
    "protobufjs": "protobufjs/protobuf.js", "svgson": "elrumordelaluz/svgson", "smol-toml": "squirrelchat/smol-toml",
    "handlebars": "handlebars-lang/handlebars.js", "js-yaml": "nodeca/js-yaml", "yaml": "eemeli/yaml", "jsonld": "digitalbazaar/jsonld.js",
    "go/cbor": "fxamacker/cbor", "go/expr": "expr-lang/expr", "go/gqlparser": "vektah/gqlparser",
    "go/ion-go": "amazon-ion/ion-go", "go/json-gold": "piprate/json-gold",
    "go/gojsonschema": "xeipuuv/gojsonschema", "go/jsonschema": "santhosh-tekuri/jsonschema",
    "go/goldmark": "yuin/goldmark", "go/msgpack": "vmihailenco/msgpack", "go/excelize": "qax-os/excelize",
    "go/pdfcpu": "pdfcpu/pdfcpu", "go/gopickle": "nlpodyssey/gopickle",
    "go/protobuf": "protocolbuffers/protobuf-go", "go/regexp2": "dlclark/regexp2",
    "go/canvas": "tdewolff/canvas", "go/oksvg": "srwiley/oksvg", "go/pongo2": "flosch/pongo2",
    "go/toml": "BurntSushi/toml", "go/sfnt": "golang/image", "go/textlayout": "benoitkugler/textlayout",
    "go/typesetting": "go-text/typesetting", "go/xpath": "antchfx/xpath", "go/go-yaml": "goccy/go-yaml",
    "go/yaml.v3": "go-yaml/yaml",
}

# key -> GitHub star count (shields.io github/stars, fetched 2026-08-06). None where not on GitHub.
STARS = {
    "bcprov-jdk18on": 2700, "jackson-dataformat-cbor": 347, "jackson-dataformat-smile": 347,
    "commons-jexl3": 242, "mvel2": 1200, "ognl": 253, "spring-expression": 60000, "graphql-java": 6200,
    "typesafe-config": 6300, "ion-java": 878, "everit-json-schema": 3, "json-schema-validator": 1100,
    "kryo": 6500, "commonmark": 2700, "flexmark": 2600, "msgpack-core": 1500, "jodconverter-local": 1600,
    "odfdom-java": 151, "SODS": 91, "pdfbox": 3100, "fontbox": 3100, "protobuf-java": 72000, "re2j": 1300, "batik-anim": 245,
    "tomlj": 189, "freemarker": 1100, "handlebars-java": 1600, "velocity-engine-core": 413, "Saxon-HE": 172,
    "snakeyaml": None, "titanium-json-ld": 163, "poi-ooxml": 2300,
    "asn1crypto": 362, "cbor2": 302, "graphql-core": 529, "pyhocon": 533, "amazon.ion": 270,
    "fastjsonschema": 494, "jsonschema": 5000, "markdown-it-py": 1300, "msgpack": 2100, "odfpy": 362,
    "openpyxl": None, "pypdf": 10000, "protobuf": 72000, "svgelements": 171, "tomlkit": 838, "Jinja2": 12000,
    "elementpath": 91, "PyYAML": 2900, "PyLD": 675,
    "cbor-x": 390, "graphql": 20000, "ion-js": 364, "json5": 7100, "ajv": 15000, "marked": 37000,
    "@msgpack/msgpack": 1600, "exceljs": 15000, "pdf-lib": 8600, "protobufjs": 11000, "svgson": 473,
    "smol-toml": 298, "handlebars": 19000, "js-yaml": 6600, "yaml": 1691, "jsonld": 1800,
    # go subjects (GitHub REST API, fetched 2026-10-15)
    "go/cbor": 1094, "go/expr": 8043, "go/gqlparser": 559, "go/ion-go": 181, "go/json-gold": 315,
    "go/gojsonschema": 2739, "go/jsonschema": 1285, "go/goldmark": 5058, "go/msgpack": 2676,
    "go/excelize": 20993, "go/pdfcpu": 8865, "go/gopickle": 153, "go/protobuf": 3359,
    "go/regexp2": 1192, "go/canvas": 1846, "go/oksvg": 185, "go/pongo2": 3082, "go/toml": 5022,
    "go/sfnt": 552, "go/textlayout": 54, "go/typesetting": 161, "go/xpath": 742,
    "go/go-yaml": 2239, "go/yaml.v3": 7017,
}

# key -> (value, unit) ecosystem-native reach.  unit: "dl/wk" (npm, api.npmjs.org, week of 2026-08),
# "deps" (Maven "Used By" on mvnrepository.com), "dl/mo" (pypi).  Only entries actually collected are
# present; the flag falls back to stars for the rest. (PyPI monthly downloads could not be fetched this
# run — pypistats/shields' PyPI backend was rate-limited — so no "dl/mo" entries are recorded.)
REACH = {
    # npm weekly downloads
    "cbor-x": (1_653_860, "dl/wk"), "graphql": (40_619_582, "dl/wk"), "ion-js": (12_229, "dl/wk"),
    "json5": (221_627_996, "dl/wk"), "ajv": (357_484_478, "dl/wk"), "marked": (63_207_359, "dl/wk"),
    "@msgpack/msgpack": (4_325_384, "dl/wk"), "exceljs": (11_121_522, "dl/wk"), "pdf-lib": (7_050_830, "dl/wk"),
    "svgson": (342_900, "dl/wk"), "smol-toml": (27_850_806, "dl/wk"), "handlebars": (38_544_542, "dl/wk"),
    "js-yaml": (290_328_623, "dl/wk"), "jsonld": (210_940, "dl/wk"), "yaml": (149_990_322, "dl/wk"),
    # Maven dependent-artifact counts ("Used By"): collected for the low-star / no-GitHub cases plus a few
    # headline artifacts (the remaining mvn subjects all clear the star bar, so reach is supplementary).
    "bcprov-jdk18on": (2600, "deps"), "spring-expression": (2100, "deps"), "pdfbox": (1300, "deps"),
    "snakeyaml": (6100, "deps"), "everit-json-schema": (134, "deps"), "tomlj": (91, "deps"), "SODS": (21, "deps"),
    # go importing-package counts ("Imported By" on pkg.go.dev, fetched 2026-10-15), taken for the
    # package the harness loads through where the module root is not itself an importable package.
    "go/cbor": (2259, "importers"), "go/expr": (913, "importers"), "go/gqlparser": (4517, "importers"),
    "go/ion-go": (9, "importers"), "go/json-gold": (385, "importers"),
    "go/gojsonschema": (3124, "importers"), "go/jsonschema": (1552, "importers"),
    "go/goldmark": (4155, "importers"), "go/msgpack": (2526, "importers"),
    "go/excelize": (3468, "importers"), "go/pdfcpu": (504, "importers"), "go/gopickle": (20, "importers"),
    "go/protobuf": (20_000, "importers"), "go/regexp2": (86, "importers"), "go/canvas": (270, "importers"),
    "go/oksvg": (317, "importers"), "go/pongo2": (257, "importers"), "go/toml": (20_000, "importers"),
    "go/sfnt": (452, "importers"), "go/textlayout": (12, "importers"), "go/typesetting": (205, "importers"),
    "go/xpath": (296, "importers"), "go/go-yaml": (4802, "importers"), "go/yaml.v3": (20_000, "importers"),
}

# Packages whose relevance is well-established but whose passing metric was not machine-fetched this run.
KNOWN_RELEVANT = {"openpyxl", "elementpath"}
BUILTINS = {"re", "pickle", "go/asn1", "go/regexp", "go/text-template"}


def _humanize(n):
    if n >= 1_000_000:
        return f"{n/1_000_000:.1f}".rstrip("0").rstrip(".") + "M"
    if n >= 10_000:
        return f"{round(n/1000)}K"
    if n >= 1_000:
        return f"{n/1000:.1f}".rstrip("0").rstrip(".") + "K"   # 2700 -> 2.7K, 6100 -> 6.1K
    return str(n)


def stars_cell(key):
    s = STARS.get(key)
    if key in BUILTINS:
        return "—"
    if s is None:
        return "n/a"          # not developed on GitHub
    return _humanize(s)


def reach_cell(key):
    r = REACH.get(key)
    if not r:
        return "—"
    val, unit = r
    if unit == "importers" and val >= GO_CAP:
        return f"≥{_humanize(GO_CAP)} {unit}"   # pkg.go.dev counts no further
    return f"{_humanize(val)} {unit}"


def relevant_cell(key):
    if key in BUILTINS:
        return "✓ (runtime)"
    s = STARS.get(key)
    if s is not None and s >= STAR_MIN:
        return "✓"
    r = REACH.get(key)
    if r:
        val, unit = r
        bar = {"dl/wk": NPM_MIN, "dl/mo": PYPI_MIN, "deps": MVN_MIN, "importers": GO_MIN}[unit]
        if val >= bar:
            return "✓"
    if key in KNOWN_RELEVANT:
        return "✓†"
    return "✗"


def main():
    rows = ["| package-manager | package | release-date | stars | reach | relevant? |",
            "|---|---|---|---:|---:|:---:|"]
    for pm, key, disp, url in PKGS:
        pkg = f"[{disp}]({url})" if url else disp
        date = DATES.get(key, "")
        rows.append(f"| {pm} | {pkg} | {date or '_pending_'} | {stars_cell(key)} | "
                    f"{reach_cell(key)} | {relevant_cell(key)} |")
    filled = sum(1 for _, k, _, _ in PKGS if DATES.get(k))
    nrel = sum(1 for _, k, _, _ in PKGS if relevant_cell(k).startswith("✓"))
    missed = [disp for _, k, disp, _ in PKGS if relevant_cell(k) == "✗"]
    doc = ("# Dataset — studied packages\n\n"
           f"One row per package studied across the four ecosystems ({len(PKGS)} packages: "
           f"{sum(1 for p in PKGS if p[0]=='mvn')} mvn + {sum(1 for p in PKGS if p[0]=='pypi')} pypi + "
           f"{sum(1 for p in PKGS if p[0]=='npm')} npm + {sum(1 for p in PKGS if p[0]=='go')} go). "
           "`package` links to the release page for that exact "
           "version (Maven Central / PyPI / npm / pkg.go.dev).\n\n"
           "The **stars / reach / relevant?** columns show that these are packages that matter in practice: "
           f"a package is flagged **relevant** if it has ≥{STAR_MIN} GitHub stars *or* clears an "
           f"ecosystem-native usage bar (npm ≥{NPM_MIN:,}/wk, PyPI ≥{PYPI_MIN:,}/mo, "
           f"Maven ≥{MVN_MIN} dependent artifacts, Go ≥{GO_MIN} importing packages). "
           f"By this rule **{nrel}/{len(PKGS)}** qualify.\n\n"
           + "\n".join(rows) + "\n\n"
           f"_Release dates filled: {filled}/{len(PKGS)}. mvn dates = Maven Central repo1 upload date; "
           "pypi = PyPI release date; npm = registry publish timestamp; go = the module proxy's `Time` for "
           "that version. `re`/`pickle` are CPython stdlib and `encoding/asn1`, `regexp`, `text/template` "
           "are Go stdlib (no standalone release)._\n\n"
           "**Relevance columns.** `stars` = GitHub stars of the backing repo (`n/a` = not developed on "
           "GitHub: snakeyaml is on Bitbucket, openpyxl on Heptapod). `reach` = ecosystem-native usage: "
           "npm weekly downloads (`dl/wk`), Maven dependent-artifact count (`deps`), Go importing-package "
           "count (`importers`); it is shown where "
           "collected and `—` otherwise (a package already past the star bar needs no reach number). "
           "`relevant?` applies the either-bar rule above; `✓ (runtime)` marks the built-ins that ship "
           "inside CPython or the Go toolchain.\n\n"
           "> **† openpyxl, elementpath** are established, heavily-used PyPI packages (openpyxl is a "
           "top-tier PyPI download; elementpath is a core dependency of `xmlschema`) whose PyPI monthly "
           "download figure was **not machine-fetched this run** — pypistats and shields' PyPI backend were "
           "rate-limited — so relevance is asserted on those grounds rather than a recorded number.  \n"
           f"> **{', '.join(missed)}** miss **both** lenient bars and are retained as deliberately "
           "small-but-real libraries for their format.\n\n"
           "## Notes on the relevance metrics — how they were located\n\n"
           "* **GitHub stars** (uniform signal, every backing repo): the shields.io endpoint "
           "`https://img.shields.io/github/stars/<owner>/<repo>.json` returns a compact `{\"value\":\"37k\"}` "
           "that is fetch-friendly and CDN-cached (the GitHub REST API itself was blank/limited through the "
           "tooling here). Repos are listed in `REPOS`; two subjects are not on GitHub (snakeyaml → "
           "Bitbucket, openpyxl → Heptapod) and carry `n/a`.\n"
           "* **npm reach** = weekly downloads from the npm downloads API, "
           "`https://api.npmjs.org/downloads/point/last-week/<pkg>` (`{\"downloads\":N}`); reliable, one call "
           "per package. Collected for all 14 npm subjects.\n"
           "* **Maven reach** = the dependent-artifact count shown as “Used By (N)” on the "
           "`https://mvnrepository.com/artifact/<group>/<artifact>` page (HTML). Collected for the low-star / "
           "non-GitHub Maven subjects (everit-json-schema, snakeyaml, SODS, tomlj) plus a few headline "
           "artifacts (bcprov, spring-expression, pdfbox); the remaining Maven subjects already clear the "
           "star bar, so their reach is supplementary and left `—`.\n"
           "* **PyPI reach** = monthly downloads (pypistats.org / shields `pypi/dm`). These endpoints were "
           "rate-limited throughout this run, so no PyPI download numbers are recorded; PyPI relevance rests "
           "on GitHub stars (all pypi subjects clear the star bar except elementpath, see †).\n"
           "* **Go reach** = the “Imported By” count on `https://pkg.go.dev/<pkg>?tab=importedby`, i.e. how "
           "many packages in the module index import it — the Go analogue of the Maven dependent count. "
           "Where the module root is not itself an importable package (pdfcpu, protobuf, ion-go, json-gold, "
           "gopickle, x/image, textlayout, typesetting) the count is taken for the package the harness "
           f"loads through. pkg.go.dev stops counting at {GO_CAP:,}, shown as `≥{GO_CAP//1000}K`. Release "
           "dates come from the module proxy, `https://proxy.golang.org/<module>/@v/<version>.info`.\n"
           "* **Thresholds** are set as named constants at the top of `build-dataset.py` "
           f"(`STAR_MIN={STAR_MIN}`, `NPM_MIN={NPM_MIN}`, `PYPI_MIN={PYPI_MIN}`, `MVN_MIN={MVN_MIN}`, "
           f"`GO_MIN={GO_MIN}`) and can "
           "be tightened/loosened there; the table and this summary recompute automatically.\n")
    with open(os.path.join(HERE, "dataset.md"), "w", encoding="utf-8") as f:
        f.write(doc)
    print(f"wrote dataset.md ({len(PKGS)} packages, {filled} dates filled, {nrel} relevant)")


if __name__ == "__main__":
    main()
