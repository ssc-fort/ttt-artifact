# Library filters that restrict traversals (DoS-prevention by design)

For each investigated library we looked at whether it ships mechanisms that bound the recursive
traversal / allocation a parser performs, and thereby prevent stack overflows and combinatorial
"bombs". We distinguish:

- **default → exception** — a filter that is **on by default** and rejects the crafted input with an
  exception. These are the "generated input violates precondition" rows in `analysis-summary(-old).md`.
- **default → bounded** — a filter on by default that silently caps the traversal (no exception, no DoS).
- **API — available, unused** — a filter reachable through some configuration API that the PoV does
  **not** set, so the DoS we observe when running the PoV is *not* prevented (but could be).
- **none** — no applicable library filter found; the DoS is only bounded by the JVM/interpreter stack.

Filter **kinds** used below: *depth* (traversal/recursion depth), *width* (fan-out / collection
length), *size* (max bytes / allocation), *cycle* (reference-cycle detection), *allow/deny*
(whitelist/blacklist of constructs, types or values).

This is the **first batch of 10 packages** — please confirm the approach/format before I continue
with the rest.

## Results

| # | Library `artifact` (format, eco) | Filter & kind | Default behaviour | Configurable API | Case | Effect on our PoV | Provenance |
|---|---|---|---|---|---|---|---|
| 1 | **jackson-dataformat-cbor / -smile** (CBOR, mvn) — pinned **2.11.0** | `StreamReadConstraints`: max **depth** (default 1000), max string / number length (**size**) | *Absent in 2.11* (feature added in jackson-core **2.15**); ≥2.15 defaults depth=1000 | `JsonFactory.builder().streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(n).maxStringLength(n)…)` | **API — available, unused** (and version-gated) | `nested-array/-object` → **stackoverflow** (no constraint in 2.11); upgrading to ≥2.15 would throw `StreamConstraintsException` instead | [wiki](https://github.com/FasterXML/jackson-core/wiki/StreamReadConstraints), [javadoc](https://javadoc.io/static/com.fasterxml.jackson.core/jackson-core/2.15.0/com/fasterxml/jackson/core/StreamReadConstraints.html), [3.0 depth→500 issue #1233](https://github.com/FasterXML/jackson-core/issues/1233) |
| 1b | *(same, big-length instance)* | declared-length-vs-available-data consistency (**size**) | on by default | — | **default → exception** | `03-big-length-string` → precondition `JsonEOFException` (unexpected end-of-input for the over-declared length) | as above (jackson-core) |
| 2 | **poi-ooxml** (poi, mvn) | `ZipSecureFile` inflate-ratio (**size**, zip-bomb), `setMaxEntrySize` / `setMaxTextSize` (**size**), `IOUtils.setByteArrayMaxOverride` (**size**) | ratio default **0.01** (rejects >100:1 compression); per-entry/text caps | `ZipSecureFile.setMinInflateRatio(d)`, `setMaxEntrySize(l)`, `setMaxTextSize(l)`, `IOUtils.setByteArrayMaxOverride(n)` | **default → exception** (zip/size) **+ none** (no depth filter) | zip/size filters don't cover our vectors; `02-nested-formula` → **stackoverflow** (no formula-depth filter); `06-opc-relationship-graph` → precondition `InvalidOperationException` (default OPC consistency guard) | [ZipSecureFile javadoc](https://poi.apache.org/apidocs/dev/org/apache/poi/openxml4j/util/ZipSecureFile.html), [IOUtils](https://developer.adobe.com/experience-manager/reference-materials/cloud-service/javadoc/org/apache/poi/util/IOUtils.html) |
| 3 | **markdown-it-py** (Markdown, pypi) | `maxNesting` (**depth**, recursion limit) | **default 20**; deeper nesting is emitted as text (no exception) | `MarkdownIt(options_update={"maxNesting": n})` | **default → bounded** | all 4 instances (`nested-blockquote/-brackets/-emphasis`, `wide-paragraphs`) stay **timeout/bounded** — the default cap prevents the SOF that Java commonmark/flexmark suffer | [utils source](https://markdown-it-py.readthedocs.io/en/latest/_modules/markdown_it/utils.html), [markdown-it issue #1025](https://github.com/markdown-it/markdown-it/issues/1025) |
| 4 | **msgpack** (MessagePack, pypi) | nesting limit → `StackError` (**depth**); `max_str_len/bin_len/array_len/map_len/ext_len` (**size/width**) | **on by default** (nesting cap; length caps auto-derived from buffer size) | `Unpacker(max_array_len=…, max_map_len=…, max_buffer_size=…)`, `unpackb(…, max_…)` | **default → exception** | `01-nested-array` → precondition `StackError`; `02-big-length-array` → precondition `ValueError` (declared length > buffer) | [`_unpacker.pyx`](https://github.com/msgpack/msgpack-python/blob/main/msgpack/_unpacker.pyx), [`fallback.py`](https://github.com/msgpack/msgpack-python/blob/main/msgpack/fallback.py), [API docs](https://msgpack-python.readthedocs.io/en/latest/api.html) |
| 5 | **commons-jexl3** (EL, mvn) | `JexlFeatures` (**allow/deny** of syntax: loops, side-effects, script blocks…), `JexlPermissions` (**allow/deny** of classes/methods) | restricted **permissions** default since 3.3 (class access); features all enabled | `new JexlBuilder().features(f).permissions(p)`; `JexlFeatures` setters | **API — available, unused** — *but no expression-**depth** filter exists* | `01-nested-parens / 03-nested-arithmetic` → **stackoverflow**; JexlFeatures/Permissions cannot bound expression nesting, so they do not prevent it | [JexlFeatures javadoc](https://commons.apache.org/proper/commons-jexl/apidocs/org/apache/commons/jexl3/JexlFeatures.html), [JexlBuilder.java](https://github.com/apache/commons-jexl/blob/master/src/main/java/org/apache/commons/jexl3/JexlBuilder.java) |
| 6 | **typesafe-config** (HOCON, mvn) | substitution **cycle** detection | **on by default** in `Config.resolve()` | `ConfigResolveOptions` (e.g. `setAllowUnresolved`) | **default → exception** (cycle) **+ none** (no expansion cap) | `04-substitution-cycle` → precondition `ConfigException$UnresolvedSubstitution`; `03-substitution-bomb` → **out-of-memory** (no size cap on `${a}${a}` doubling) | [`ConfigException.UnresolvedSubstitution`](https://lightbend.github.io/config/latest/api/com/typesafe/config/ConfigException.UnresolvedSubstitution.html), [repo](https://github.com/lightbend/config) |
| 7 | **kryo** (Kryo, mvn) | `Kryo.setMaxDepth(int)` (**depth** of object graph) | **off** (unlimited depth) | `kryo.setMaxDepth(n)` → throws `KryoException` past `n` | **API — available, unused** | `01-nested-collection / 02-nested-map` → **stackoverflow**; `setMaxDepth` would convert this into a bounded exception | [kryo repo](https://github.com/EsotericSoftware/kryo), [deep-graph SOF issue #103](https://github.com/EsotericSoftware/kryo/issues/103) |
| 8 | **Saxon-HE** (XSLT-XPath, mvn) | *(no expression-nesting filter)* | — (bounded only by JVM `-Xss`) | none (`FeatureKeys` has no nesting-depth option; only `-Xss` / tail-recursion) | **none** | `01-nested-parens / 03-nested-arithmetic / 04-flat-arithmetic` → **stackoverflow**, not preventable via a Saxon API | [FeatureKeys javadoc](https://www.saxonica.com/html/documentation12/javadoc/net/sf/saxon/lib/FeatureKeys.html), [recursion-depth thread](https://saxonica.plan.io/boards/3/topics/3732) |
| 9 | **bouncycastle** `bcprov-jdk18on` (ASN1, mvn) | declared-length-vs-available-data checks (**size**), post CVE-2019-17359 / CVE-2023-33202 | **on by default** (≥1.64 / ≥1.73) | — (no user depth API; parsing is lazy) | **default → exception / bounded** (size) **+ none** (no depth API) | lazy parsing means nested SEQUENCE/SET → **timeout** rather than SOF; over-declared length is rejected early | [CVE-2019-17359](https://www.cvedetails.com/cve/CVE-2019-17359/), [bc-java](https://github.com/bcgit/bc-java) |
| 10 | **everit-json-schema** (JSONSchema, mvn) | *(no `$ref`/recursion-depth limit)*; `ValidationException` is schema validation, **not** a DoS filter | — | none | **none** | `01-recursive-ref / 03-deep-nested / 05-nested-array-items` → **stackoverflow**; `02-nested-anyof / 04-redos-pattern` → precondition `ValidationException` (the *instance* fails the schema — a validation outcome, not a traversal guard) | [SOF on combined schemas #17](https://github.com/everit-org/json-schema/issues/17), [repo](https://github.com/everit-org/json-schema) |
| 11 | **protobuf** (Protobuf, pypi) — **7.35** | recursion/nesting **depth** limit (default **100**), post CVE-2024-7254 | **on by default** | *(fixed at the C/upb level; no public raise on `ParseFromString`)* | **default → exception** (depth) | `01-nested-groups` → precondition `DecodeError` ("too many levels of nesting"); no entity-expansion vector exists (flat binary) | [CVE-2024-7254](https://dailycve.com/protobufjs-denial-of-service-dos-via-uncontrolled-recursion-cve-2024-7254-medium/), [protobuf-python OOM advisory](https://github.com/protocolbuffers/protobuf/security/advisories/GHSA-8qvm-5x2c-j2w7) |
| 12 | **protobufjs** (Protobuf, npm) — **≥7.2.5 / 8.x** | max recursion **depth** guard ("max depth exceeded"), added for CVE-2024-7254 | **on by default** | — | **default → exception** (depth) | `01-nested-groups` → guarded → **bounded/timeout** (the npm harness swallows the caught guard error); pre-patch (<7.2.5) overflows the stack | [CVE-2024-7254 (protobufjs)](https://dailycve.com/protobufjs-denial-of-service-dos-via-uncontrolled-recursion-cve-2024-7254-medium/) |
| 13 | **protobuf-java** (Protobuf, mvn) — **4.28** | `CodedInputStream` recursion **depth** limit (default **100**) | **on by default** | `CodedInputStream.setRecursionLimit(n)` | **API — available, used (default on)**; `02-raised-limit` disables it | `01-nested-groups` → precondition `InvalidProtocolBufferException`; `02-raised-limit` (limit → `MAX_VALUE`) → **stackoverflow** (CVE-2024-7254) | [CodedInputStream javadoc](https://protobuf.dev/reference/java/api-docs/com/google/protobuf/CodedInputStream.html), [Any nesting bypass #25071](https://github.com/protocolbuffers/protobuf/issues/25071) |
| 14 | **re** (Regex, pypi) — builtin | *(no nesting-depth guard on the compiler)*; recursion-limited only by `sys.setrecursionlimit` | — | safe engine: **RE2** via `google-re2` / `pyre2` (linear-time, DFA) | **none** (vulnerable) **+ safe alt via different engine** | `01-nested-groups-compile` → **stackoverflow** (`RecursionError` at depth ~500) — recursive-descent compiler | [ReDoS SoK](https://arxiv.org/pdf/2406.11618), [RE2](https://github.com/google/re2) |
| 15 | **re2j** (Regex, mvn) — **1.8** | linear-time DFA/NFA engine (the ReDoS-safe alternative to `java.util.regex`); compiler expected bounded (program-size limits, not recursive-descent) | **on by default** (safe engine by construction) | — (this *is* the safe engine) | **safe engine** — *PoVs pending TTT* | expected `01-nested-groups-compile` → **bounded / other error** (contrast: Python `re` + `java.util.regex` are recursive-descent → SOF) | [RE2/J](https://github.com/google/re2j), [ReDoS SoK](https://arxiv.org/pdf/2406.11618) |

## Notes

- **Removed 2026-09-03:** the **RegExp** (Regex, npm) row — V8's Irregexp compiles *iteratively*
  and caps pattern size (`SyntaxError` at ~10⁵ groups), so its PoV was bounded rather than a
  stack-overflow. It went with the npm Regex experiment when the Jelly call-graph backend replaced
  js-callgraph; the row and its PoV are recoverable from git history. The Regex format is still
  covered by rows 14 (pypi `re`) and 15 (mvn RE2/J).

- **Two clean examples of your case (1) — default filter → precondition exception:** msgpack
  (`StackError` on nesting; `ValueError` on over-declared length), typesafe-config
  (`UnresolvedSubstitution` on a substitution cycle), and the jackson / bouncycastle length-consistency
  checks (`JsonEOFException`, rejected DER lengths).
- **Two clean examples of your case (2) — filter available via API, unused → DoS still observed:**
  kryo (`setMaxDepth`) and jackson ≥2.15 (`StreamReadConstraints.maxNestingDepth`). Enabling either
  would turn the observed `stackoverflow` into a bounded exception.
- **Genuinely unprotected (no applicable filter):** Saxon-HE and everit-json-schema have no
  depth/nesting limit for the recursive-descent traversal we exploit; commons-jexl3 has rich
  allow/deny filters but none of them bound expression nesting depth.
- **Bounded by design (default):** markdown-it-py's `maxNesting=20` is why its ports are
  discriminators rather than crashes.
- Filter kinds observed so far: **depth** (jackson, kryo, markdown-it, msgpack-nesting), **size**
  (jackson string/number, poi, msgpack lengths, bouncycastle), **width** (msgpack array/map len),
  **cycle** (typesafe-config), **allow/deny** (commons-jexl3). No library in this batch used a
  *value whitelist* as a DoS control.
