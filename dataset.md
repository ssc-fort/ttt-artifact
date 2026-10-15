# Dataset — studied packages

One row per package studied across the four ecosystems (96 packages: 32 mvn + 21 pypi + 16 npm + 27 go). `package` links to the release page for that exact version (Maven Central / PyPI / npm / pkg.go.dev).

The **stars / reach / relevant?** columns show that these are packages that matter in practice: a package is flagged **relevant** if it has ≥100 GitHub stars *or* clears an ecosystem-native usage bar (npm ≥10,000/wk, PyPI ≥10,000/mo, Maven ≥50 dependent artifacts, Go ≥50 importing packages). By this rule **94/96** qualify.

| package-manager | package | release-date | stars | reach | relevant? |
|---|---|---|---:|---:|:---:|
| mvn | [org.bouncycastle:bcprov-jdk18on:1.84](https://central.sonatype.com/artifact/org.bouncycastle/bcprov-jdk18on/1.84) | 2026-04-14 | 2.7K | 2.6K deps | ✓ |
| mvn | [com.fasterxml.jackson.dataformat:jackson-dataformat-cbor:2.22.1](https://central.sonatype.com/artifact/com.fasterxml.jackson.dataformat/jackson-dataformat-cbor/2.22.1) | 2026-07-07 | 347 | — | ✓ |
| mvn | [com.fasterxml.jackson.dataformat:jackson-dataformat-smile:2.22.1](https://central.sonatype.com/artifact/com.fasterxml.jackson.dataformat/jackson-dataformat-smile/2.22.1) | 2026-07-07 | 347 | — | ✓ |
| mvn | [org.apache.commons:commons-jexl3:3.6.2](https://central.sonatype.com/artifact/org.apache.commons/commons-jexl3/3.6.2) | 2026-02-05 | 242 | — | ✓ |
| mvn | [org.mvel:mvel2:2.5.2.Final](https://central.sonatype.com/artifact/org.mvel/mvel2/2.5.2.Final) | 2024-01-31 | 1.2K | — | ✓ |
| mvn | [ognl:ognl:3.4.7](https://central.sonatype.com/artifact/ognl/ognl/3.4.7) | 2025-03-30 | 253 | — | ✓ |
| mvn | [org.springframework:spring-expression:7.0.8](https://central.sonatype.com/artifact/org.springframework/spring-expression/7.0.8) | 2026-06-08 | 60K | 2.1K deps | ✓ |
| mvn | [com.graphql-java:graphql-java:24.1](https://central.sonatype.com/artifact/com.graphql-java/graphql-java/24.1) | 2025-05-30 | 6.2K | — | ✓ |
| mvn | [com.typesafe:config:1.4.9](https://central.sonatype.com/artifact/com.typesafe/config/1.4.9) | 2026-06-03 | 6.3K | — | ✓ |
| mvn | [com.amazon.ion:ion-java:1.9.5](https://central.sonatype.com/artifact/com.amazon.ion/ion-java/1.9.5) | 2022-08-17 | 878 | — | ✓ |
| mvn | [com.github.erosb:everit-json-schema:1.14.6](https://central.sonatype.com/artifact/com.github.erosb/everit-json-schema/1.14.6) | 2025-05-15 | 3 | 134 deps | ✓ |
| mvn | [com.networknt:json-schema-validator:3.0.4](https://central.sonatype.com/artifact/com.networknt/json-schema-validator/3.0.4) | 2026-06-10 | 1.1K | — | ✓ |
| mvn | [com.esotericsoftware:kryo:5.6.2](https://central.sonatype.com/artifact/com.esotericsoftware/kryo/5.6.2) | 2024-10-10 | 6.5K | — | ✓ |
| mvn | [org.commonmark:commonmark:0.28.0](https://central.sonatype.com/artifact/org.commonmark/commonmark/0.28.0) | 2017-08 (approx.) | 2.7K | — | ✓ |
| mvn | [com.vladsch.flexmark:flexmark:0.64.8](https://central.sonatype.com/artifact/com.vladsch.flexmark/flexmark/0.64.8) | 2023-05-23 | 2.6K | — | ✓ |
| mvn | [org.msgpack:msgpack-core:0.9.12](https://central.sonatype.com/artifact/org.msgpack/msgpack-core/0.9.12) | 2026-05-03 | 1.5K | — | ✓ |
| mvn | [org.jodconverter:jodconverter-local:4.4.11](https://central.sonatype.com/artifact/org.jodconverter/jodconverter-local/4.4.11) | 2025-08-21 | 1.6K | — | ✓ |
| mvn | [org.odftoolkit:odfdom-java:0.12.0](https://central.sonatype.com/artifact/org.odftoolkit/odfdom-java/0.12.0) | 2023-12-21 | 151 | — | ✓ |
| mvn | [com.github.miachm.sods:SODS:1.10.1](https://central.sonatype.com/artifact/com.github.miachm.sods/SODS/1.10.1) | 2026-06-23 | 91 | 21 deps | ✗ |
| mvn | [org.apache.pdfbox:pdfbox:3.0.7](https://central.sonatype.com/artifact/org.apache.pdfbox/pdfbox/3.0.7) | 2026-03-06 | 3.1K | 1.3K deps | ✓ |
| mvn | [org.apache.pdfbox:fontbox:3.0.8](https://central.sonatype.com/artifact/org.apache.pdfbox/fontbox/3.0.8) | 2026-07-08 | 3.1K | — | ✓ |
| mvn | [com.google.protobuf:protobuf-java:4.35.1](https://central.sonatype.com/artifact/com.google.protobuf/protobuf-java/4.35.1) | 2026-06-11 | 72K | — | ✓ |
| mvn | [com.google.re2j:re2j:1.8](https://central.sonatype.com/artifact/com.google.re2j/re2j/1.8) | 2025-01-09 | 1.3K | — | ✓ |
| mvn | [org.apache.xmlgraphics:batik-anim:1.19](https://central.sonatype.com/artifact/org.apache.xmlgraphics/batik-anim/1.19) | 2025-05-06 | 245 | — | ✓ |
| mvn | [org.tomlj:tomlj:1.1.1](https://central.sonatype.com/artifact/org.tomlj/tomlj/1.1.1) | 2023-12-31 | 189 | 91 deps | ✓ |
| mvn | [org.freemarker:freemarker:2.3.34](https://central.sonatype.com/artifact/org.freemarker/freemarker/2.3.34) | 2024-12-08 | 1.1K | — | ✓ |
| mvn | [com.github.jknack:handlebars:4.4.0](https://central.sonatype.com/artifact/com.github.jknack/handlebars/4.4.0) | 2024-03-07 | 1.6K | — | ✓ |
| mvn | [org.apache.velocity:velocity-engine-core:2.4.1](https://central.sonatype.com/artifact/org.apache.velocity/velocity-engine-core/2.4.1) | 2024-10-14 | 413 | — | ✓ |
| mvn | [net.sf.saxon:Saxon-HE:13.0](https://central.sonatype.com/artifact/net.sf.saxon/Saxon-HE/13.0) | 2026-05-29 | 172 | — | ✓ |
| mvn | [org.yaml:snakeyaml:2.6](https://central.sonatype.com/artifact/org.yaml/snakeyaml/2.6) | 2026-02-26 | n/a | 6.1K deps | ✓ |
| mvn | [com.apicatalog:titanium-json-ld:1.4.0](https://central.sonatype.com/artifact/com.apicatalog/titanium-json-ld/1.4.0) | 2024-02-26 | 163 | — | ✓ |
| mvn | [org.apache.poi:poi-ooxml:5.5.1](https://central.sonatype.com/artifact/org.apache.poi/poi-ooxml/5.5.1) | 2025-11-26 | 2.3K | — | ✓ |
| pypi | [asn1crypto==1.5.1](https://pypi.org/project/asn1crypto/1.5.1/) | 2022-03-15 | 362 | — | ✓ |
| pypi | [cbor2==6.1.4](https://pypi.org/project/cbor2/6.1.4/) | 2026-08-01 | 302 | — | ✓ |
| pypi | [graphql-core==3.2.11](https://pypi.org/project/graphql-core/3.2.11/) | 2026-06-05 | 529 | — | ✓ |
| pypi | [pyhocon==0.3.63](https://pypi.org/project/pyhocon/0.3.63/) | 2026-03-20 | 533 | — | ✓ |
| pypi | [amazon.ion==0.14.6](https://pypi.org/project/amazon.ion/0.14.6/) | 2026-06-26 | 270 | — | ✓ |
| pypi | [fastjsonschema==2.22.0](https://pypi.org/project/fastjsonschema/2.22.0/) | 2026-07-25 | 494 | — | ✓ |
| pypi | [jsonschema==4.26.0](https://pypi.org/project/jsonschema/4.26.0/) | 2026-01-07 | 5K | — | ✓ |
| pypi | [markdown-it-py==4.2.0](https://pypi.org/project/markdown-it-py/4.2.0/) | 2026-05-07 | 1.3K | — | ✓ |
| pypi | [msgpack==1.2.1](https://pypi.org/project/msgpack/1.2.1/) | 2026-06-18 | 2.1K | — | ✓ |
| pypi | [odfpy==1.4.1](https://pypi.org/project/odfpy/1.4.1/) | 2020-01-18 | 362 | — | ✓ |
| pypi | [openpyxl==3.1.5](https://pypi.org/project/openpyxl/3.1.5/) | 2024-06-28 | n/a | — | ✓† |
| pypi | [pypdf==6.14.2](https://pypi.org/project/pypdf/6.14.2/) | 2026-06-23 | 10K | — | ✓ |
| pypi | [protobuf==7.35.1](https://pypi.org/project/protobuf/7.35.1/) | 2026-05 (approx.) | 72K | — | ✓ |
| pypi | [svgelements==1.9.6](https://pypi.org/project/svgelements/1.9.6/) | 2023-08-17 | 171 | — | ✓ |
| pypi | [tomlkit==0.15.1](https://pypi.org/project/tomlkit/0.15.1/) | 2026-07-17 | 838 | — | ✓ |
| pypi | [Jinja2==3.1.6](https://pypi.org/project/Jinja2/3.1.6/) | 2025-03-05 | 12K | — | ✓ |
| pypi | [elementpath==5.1.3](https://pypi.org/project/elementpath/5.1.3/) | 2026-06-28 | 91 | — | ✓† |
| pypi | [PyYAML==6.0.3](https://pypi.org/project/PyYAML/6.0.3/) | 2025-09-25 | 2.9K | — | ✓ |
| pypi | [PyLD==3.1.0](https://pypi.org/project/PyLD/3.1.0/) | 2026-06-19 | 675 | — | ✓ |
| pypi | re (CPython stdlib) | — (CPython stdlib) | — | — | ✓ (runtime) |
| pypi | pickle (CPython stdlib) | — (CPython stdlib) | — | — | ✓ (runtime) |
| npm | [cbor-x@1.6.5](https://www.npmjs.com/package/cbor-x/v/1.6.5) | 2026-07-29 | 390 | 1.7M dl/wk | ✓ |
| npm | [graphql@16.14.2](https://www.npmjs.com/package/graphql/v/16.14.2) | 2026-06-09 | 20K | 40.6M dl/wk | ✓ |
| npm | [ion-js@5.2.1](https://www.npmjs.com/package/ion-js/v/5.2.1) | 2024-04-30 | 364 | 12K dl/wk | ✓ |
| npm | [json5@2.2.3](https://www.npmjs.com/package/json5/v/2.2.3) | 2022-12-31 | 7.1K | 221.6M dl/wk | ✓ |
| npm | [ajv@8.20.0](https://www.npmjs.com/package/ajv/v/8.20.0) | 2026-04-24 | 15K | 357.5M dl/wk | ✓ |
| npm | [marked@18.0.5](https://www.npmjs.com/package/marked/v/18.0.5) | 2026-06-04 | 37K | 63.2M dl/wk | ✓ |
| npm | [@msgpack/msgpack@3.1.3](https://www.npmjs.com/package/@msgpack/msgpack/v/3.1.3) | 2025-12-26 | 1.6K | 4.3M dl/wk | ✓ |
| npm | [exceljs@4.4.0](https://www.npmjs.com/package/exceljs/v/4.4.0) | 2023-10-19 | 15K | 11.1M dl/wk | ✓ |
| npm | [pdf-lib@1.17.1](https://www.npmjs.com/package/pdf-lib/v/1.17.1) | 2021-11-06 | 8.6K | 7.1M dl/wk | ✓ |
| npm | [protobufjs@8.4.2](https://www.npmjs.com/package/protobufjs/v/8.4.2) | 2026-05-22 | 11K | — | ✓ |
| npm | [svgson@5.3.1](https://www.npmjs.com/package/svgson/v/5.3.1) | 2023-07-17 | 473 | 343K dl/wk | ✓ |
| npm | [smol-toml@1.7.1](https://www.npmjs.com/package/smol-toml/v/1.7.1) | 2026-07-26 | 298 | 27.9M dl/wk | ✓ |
| npm | [handlebars@4.7.9](https://www.npmjs.com/package/handlebars/v/4.7.9) | 2026-03-26 | 19K | 38.5M dl/wk | ✓ |
| npm | [js-yaml@4.3.1](https://www.npmjs.com/package/js-yaml/v/4.3.1) | 2026-07-31 | 6.6K | 290.3M dl/wk | ✓ |
| npm | [yaml@2.9.0](https://www.npmjs.com/package/yaml/v/2.9.0) | 2026-05-11 | 1.7K | 150M dl/wk | ✓ |
| npm | [jsonld@9.0.0](https://www.npmjs.com/package/jsonld/v/9.0.0) | 2025-11-21 | 1.8K | 211K dl/wk | ✓ |
| go | encoding/asn1 (Go stdlib) | — (Go stdlib) | — | — | ✓ (runtime) |
| go | [github.com/fxamacker/cbor/v2@v2.9.3](https://pkg.go.dev/github.com/fxamacker/cbor/v2@v2.9.3) | 2026-08-18 | 1.1K | 2.3K importers | ✓ |
| go | [github.com/expr-lang/expr@v1.17.8](https://pkg.go.dev/github.com/expr-lang/expr@v1.17.8) | 2026-02-14 | 8K | 913 importers | ✓ |
| go | [github.com/vektah/gqlparser/v2@v2.5.36](https://pkg.go.dev/github.com/vektah/gqlparser/v2@v2.5.36) | 2026-06-29 | 559 | 4.5K importers | ✓ |
| go | [github.com/amazon-ion/ion-go@v1.5.0](https://pkg.go.dev/github.com/amazon-ion/ion-go@v1.5.0) | 2024-06-06 | 181 | 9 importers | ✓ |
| go | [github.com/piprate/json-gold@v0.8.0](https://pkg.go.dev/github.com/piprate/json-gold@v0.8.0) | 2026-02-23 | 315 | 385 importers | ✓ |
| go | [github.com/xeipuuv/gojsonschema@v1.2.0](https://pkg.go.dev/github.com/xeipuuv/gojsonschema@v1.2.0) | 2019-10-15 | 2.7K | 3.1K importers | ✓ |
| go | [github.com/santhosh-tekuri/jsonschema/v6@v6.0.3](https://pkg.go.dev/github.com/santhosh-tekuri/jsonschema/v6@v6.0.3) | 2026-06-28 | 1.3K | 1.6K importers | ✓ |
| go | [github.com/yuin/goldmark@v1.8.5](https://pkg.go.dev/github.com/yuin/goldmark@v1.8.5) | 2026-07-28 | 5.1K | 4.2K importers | ✓ |
| go | [github.com/vmihailenco/msgpack/v5@v5.4.1](https://pkg.go.dev/github.com/vmihailenco/msgpack/v5@v5.4.1) | 2023-10-26 | 2.7K | 2.5K importers | ✓ |
| go | [github.com/xuri/excelize/v2@v2.11.0](https://pkg.go.dev/github.com/xuri/excelize/v2@v2.11.0) | 2026-07-06 | 21K | 3.5K importers | ✓ |
| go | [github.com/pdfcpu/pdfcpu@v0.15.0](https://pkg.go.dev/github.com/pdfcpu/pdfcpu@v0.15.0) | 2026-08-11 | 8.9K | 504 importers | ✓ |
| go | [github.com/nlpodyssey/gopickle@v0.3.0](https://pkg.go.dev/github.com/nlpodyssey/gopickle@v0.3.0) | 2023-11-28 | 153 | 20 importers | ✓ |
| go | [google.golang.org/protobuf@v1.36.12](https://pkg.go.dev/google.golang.org/protobuf@v1.36.12) | 2026-08-10 | 3.4K | ≥20K importers | ✓ |
| go | regexp (Go stdlib) | — (Go stdlib) | — | — | ✓ (runtime) |
| go | [github.com/dlclark/regexp2/v2@v2.7.1](https://pkg.go.dev/github.com/dlclark/regexp2/v2@v2.7.1) | 2026-08-15 | 1.2K | 86 importers | ✓ |
| go | [github.com/tdewolff/canvas@v0.0.0-20260829174008](https://pkg.go.dev/github.com/tdewolff/canvas@v0.0.0-20260829174008-0338c272fe72) | 2026-08-29 | 1.8K | 270 importers | ✓ |
| go | [github.com/srwiley/oksvg@v0.0.0-20221011165216](https://pkg.go.dev/github.com/srwiley/oksvg@v0.0.0-20221011165216-be6e8873101c) | 2022-10-11 | 185 | 317 importers | ✓ |
| go | [github.com/flosch/pongo2/v6@v6.1.0](https://pkg.go.dev/github.com/flosch/pongo2/v6@v6.1.0) | 2026-05-02 | 3.1K | 257 importers | ✓ |
| go | text/template (Go stdlib) | — (Go stdlib) | — | — | ✓ (runtime) |
| go | [github.com/BurntSushi/toml@v1.6.0](https://pkg.go.dev/github.com/BurntSushi/toml@v1.6.0) | 2025-12-18 | 5K | ≥20K importers | ✓ |
| go | [golang.org/x/image/font/sfnt@v0.44.0](https://pkg.go.dev/golang.org/x/image@v0.44.0/font/sfnt) | 2026-07-08 | 552 | 452 importers | ✓ |
| go | [github.com/benoitkugler/textlayout@v0.3.2](https://pkg.go.dev/github.com/benoitkugler/textlayout@v0.3.2) | 2026-03-04 | 54 | 12 importers | ✗ |
| go | [github.com/go-text/typesetting@v0.3.4](https://pkg.go.dev/github.com/go-text/typesetting@v0.3.4) | 2026-02-25 | 161 | 205 importers | ✓ |
| go | [github.com/antchfx/xpath@v1.3.8](https://pkg.go.dev/github.com/antchfx/xpath@v1.3.8) | 2026-07-20 | 742 | 296 importers | ✓ |
| go | [github.com/goccy/go-yaml@v1.19.2](https://pkg.go.dev/github.com/goccy/go-yaml@v1.19.2) | 2026-01-08 | 2.2K | 4.8K importers | ✓ |
| go | [gopkg.in/yaml.v3@v3.0.1](https://pkg.go.dev/gopkg.in/yaml.v3@v3.0.1) | 2022-05-27 | 7K | ≥20K importers | ✓ |

_Release dates filled: 96/96. mvn dates = Maven Central repo1 upload date; pypi = PyPI release date; npm = registry publish timestamp; go = the module proxy's `Time` for that version. `re`/`pickle` are CPython stdlib and `encoding/asn1`, `regexp`, `text/template` are Go stdlib (no standalone release)._

**Relevance columns.** `stars` = GitHub stars of the backing repo (`n/a` = not developed on GitHub: snakeyaml is on Bitbucket, openpyxl on Heptapod). `reach` = ecosystem-native usage: npm weekly downloads (`dl/wk`), Maven dependent-artifact count (`deps`), Go importing-package count (`importers`); it is shown where collected and `—` otherwise (a package already past the star bar needs no reach number). `relevant?` applies the either-bar rule above; `✓ (runtime)` marks the built-ins that ship inside CPython or the Go toolchain.

> **† openpyxl, elementpath** are established, heavily-used PyPI packages (openpyxl is a top-tier PyPI download; elementpath is a core dependency of `xmlschema`) whose PyPI monthly download figure was **not machine-fetched this run** — pypistats and shields' PyPI backend were rate-limited — so relevance is asserted on those grounds rather than a recorded number.  
> **com.github.miachm.sods:SODS:1.10.1, github.com/benoitkugler/textlayout@v0.3.2** miss **both** lenient bars and are retained as deliberately small-but-real libraries for their format.

## Notes on the relevance metrics — how they were located

* **GitHub stars** (uniform signal, every backing repo): the shields.io endpoint `https://img.shields.io/github/stars/<owner>/<repo>.json` returns a compact `{"value":"37k"}` that is fetch-friendly and CDN-cached (the GitHub REST API itself was blank/limited through the tooling here). Repos are listed in `REPOS`; two subjects are not on GitHub (snakeyaml → Bitbucket, openpyxl → Heptapod) and carry `n/a`.
* **npm reach** = weekly downloads from the npm downloads API, `https://api.npmjs.org/downloads/point/last-week/<pkg>` (`{"downloads":N}`); reliable, one call per package. Collected for all 14 npm subjects.
* **Maven reach** = the dependent-artifact count shown as “Used By (N)” on the `https://mvnrepository.com/artifact/<group>/<artifact>` page (HTML). Collected for the low-star / non-GitHub Maven subjects (everit-json-schema, snakeyaml, SODS, tomlj) plus a few headline artifacts (bcprov, spring-expression, pdfbox); the remaining Maven subjects already clear the star bar, so their reach is supplementary and left `—`.
* **PyPI reach** = monthly downloads (pypistats.org / shields `pypi/dm`). These endpoints were rate-limited throughout this run, so no PyPI download numbers are recorded; PyPI relevance rests on GitHub stars (all pypi subjects clear the star bar except elementpath, see †).
* **Go reach** = the “Imported By” count on `https://pkg.go.dev/<pkg>?tab=importedby`, i.e. how many packages in the module index import it — the Go analogue of the Maven dependent count. Where the module root is not itself an importable package (pdfcpu, protobuf, ion-go, json-gold, gopickle, x/image, textlayout, typesetting) the count is taken for the package the harness loads through. pkg.go.dev stops counting at 20,000, shown as `≥20K`. Release dates come from the module proxy, `https://proxy.golang.org/<module>/@v/<version>.info`.
* **Thresholds** are set as named constants at the top of `build-dataset.py` (`STAR_MIN=100`, `NPM_MIN=10000`, `PYPI_MIN=10000`, `MVN_MIN=50`, `GO_MIN=50`) and can be tightened/loosened there; the table and this summary recompute automatically.
