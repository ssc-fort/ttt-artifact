# Format classes

Classifies the corpus formats by the class of their syntax, since the class determines what
resource bound a correct parser can guarantee and therefore where a loader's obligation comes from.
Results referenced below are from `analysis-summary.md` (309 PoVs, 2026-09-22).

A loader runs in two phases:

- **Parse phase**: input bytes to a syntax tree (or event/token stream).
- **Semantic phase**: everything after, i.e. resolution (aliases, substitutions, `$ref`, contexts),
  validation, type checking, object construction, evaluation.

For a context-free syntax, a correct parser is O(n) time for deterministic grammars (LL(k), LR(k))
and at most O(n³) for general CFG parsing (Earley, GLR, CYK); the AST is O(n). The only resource it
can use beyond O(n) is call-stack depth, and only when it is written recursively. Depth failure is
therefore a property of the implementation, not of the grammar.

## Classes

| # | Class | Formats in corpus | Why not a plain CFG | Standard handling | Bound a correct parser meets |
|---|---|---|---|---|---|
| 1 | **CFG over tokens** | JSON5, JSON (under JSON-LD, JSON Schema), TOML, HOCON, GraphQL, EL (JEXL, MVEL, OGNL, SpEL, expr), XPath, regex syntax, templating (Jinja2, Velocity, FreeMarker, Handlebars, pongo2, text/template), Ion text | It is one. Templating needs a modal lexer (text vs tag); XPath has lexical disambiguation (`div`, `*`). Both are finite-state | Recursive descent, JavaCC, ANTLR, Pratt, LALR | O(n) time; depth only if recursive |
| 2 | **CFG after a context-sensitive lexer** | YAML | Indentation (off-side rule); implicit keys (`a: b`, `[x]: y`) known only at the `:`; plain-scalar charset depends on flow vs block context | Scanner keeps an indent stack and emits block start/end tokens (as Python's INDENT/DEDENT); simple-key lookahead is bounded by the spec to one line and 1024 chars. The token stream is LL(1) (PyYAML `parser.py` docstring) | O(n), provided the lexer is O(1) amortised per token |
| 3 | **CFG + name matching** | XML: SVG, ODF, OOXML, XSLT | End tag must repeat the start tag's name (a copy language); attribute names unique | Stack of open element names | O(n). DTD entity expansion is semantic, not parsing |
| 4 | **Data-dependent** (length/count prefixed) | CBOR, MessagePack, Protobuf, ASN.1 BER/DER, Ion binary, Kryo, pickle opcodes, PDF stream `/Length`, ODF `number-*-repeated` | "Length n, then n bytes" is not context-free (data-dependent grammars, Jim, Mandelbaum & Walker, POPL 2010) | Read length, then consume | O(n) **iff each length/count is checked against the remaining input before allocating or iterating** |
| 5 | **Offset / pointer based** | PDF (xref, object streams), TTF (table directory, `loca`/`glyf`), ZIP container (ODF, OOXML), OLE2 FAT chains (POI) | Not a grammar over a string: the input is a graph addressed by offsets, and the parser jumps | Seek and read | None from the syntax. Offsets may overlap, share targets or cycle, so the parse/semantic boundary blurs |
| 6 | **Algorithmically defined** | Markdown (CommonMark, marked, markdown-it, goldmark, flexmark) | Lazy continuation, emphasis flanking rules, and `[foo]` is a link only if a definition exists anywhere in the document | Block pass (line-based container stack), then inline pass (delimiter stack) | None from a grammar; the spec algorithm is designed to be linear, implementations can drift |
| 7 | **Schema dependent** (orthogonal to the above) | Protobuf (field meaning), Kryo (registered classes) | Bytes are uninterpretable without an out-of-band schema | Schema supplied by the consumer | Schema is a consumer precondition |

## Parser implementation type

Whether depth fails is decided by how the parser is written, not by the class.

| Implementation | Examples in corpus | Depth behaviour | Observed |
|---|---|---|---|
| Recursive descent (hand-written) | SpEL, Saxon, POI formulas, Jinja2, typesafe-config, pyhocon, graphql-js, graphql-core, smol-toml | Call stack, unless guarded | SO in JEXL-like parsers; smol-toml guards at 1000 |
| Generated recursive (JavaCC, ANTLR) | JEXL, OGNL, Velocity, FreeMarker, tomlj | Call stack; one frame per precedence level per nesting level, so it fails early | JEXL, OGNL, Velocity, tomlj SO |
| Pratt / TDOP | elementpath | Call stack on nesting | SO |
| Table-driven / state machine / stack VM | handlebars npm (Jison LALR), json5, PyYAML scanner+parser, pickle VM | Heap stack, O(n) | Survive (handlebars npm, json5, pickle) |
| Recursive decoder (binary) | cbor-x, ion-js, msgpack-core, asn1crypto, Kryo | Call stack | SO |

## Signals by class

All 309 PoVs. Each PoV takes its format's class, except for POI and SODS, which are classified per PoV:
POI formulas are class 1, group-shape tree 3, Escher records 4, OLE2 block chains and OPC
relationships 5; SODS repeat counts are class 4. *Guard* = input rejected, or rejected from some level
on. *Survived* = the watchdog fired without a failure or a rejection.

| # | Class | PoVs | SO | OOM | blowout | guard | survived | other |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| 1 | CFG over tokens | 162 | 49 | 3 | 5 | 20 | 85 | 0 |
| 2 | CFG after context-sensitive lexer (YAML) | 26 | 4 | 0 | 3 | 4 | 15 | 0 |
| 3 | CFG + name matching (XML) | 21 | 2 | 0 | 0 | 0 | 19 | 0 |
| 4 | Data-dependent (length/count) | 63 | 8 | 1 | 1 | 14 | 38 | 1 |
| 5 | Offset / pointer based | 17 | 2 | 2 | 2 | 2 | 9 | 0 |
| 6 | Algorithmically defined (Markdown) | 20 | 1 | 0 | 0 | 0 | 19 | 0 |
| | **total** | **309** | **66** | **6** | **11** | **40** | **185** | **1** |

Where the OOM and blowout results come from:

| # | OOM / blowout PoVs | Phase |
|---|---|---|
| 1 | HOCON substitution bomb (typesafe OOM, pyhocon blowout); JSON Schema anyOf/allOf (gojsonschema ×2, go jsonschema ×2, networknt ×2) | Semantic (resolution, validation). None from the grammar |
| 2 | Alias / merge bombs (PyYAML, yaml.v3, npm yaml) | Semantic (resolution) |
| 4 | Go msgpack big declared length (OOM); Kryo HashSet bomb (blowout) | Parse (length unchecked); semantic (construction) |
| 5 | Composite glyph DAG (fontbox, sfnt, textlayout, typesetting) | Reference graph (no separate syntax phase) |

Notes:

- In classes 1 and 2, every OOM and blowout is a semantic-phase result. The grammar-level parse
  phase produced only stack overflows.
- Class 5 is mixed. The 2 SO and 8 of the 9 survived results are PDF PoVs, and those
  (nested/wide arrays and dicts) exercise only PDF's class-1 object syntax, not the xref graph.
  The 2 guards are POI OLE2 and OPC. The class-5 reference graph was actually tested only through
  TTF: all four composite-glyph-DAG PoVs failed, and only fontbox `02-composite-glyph-width` survived.
- Classes 3 and 6 produced no OOM or blowout, but their PoVs only nest; they do not target entity
  expansion (3) or the known inline-pass quadratic cases (6).
- The single *other* is Kryo `03-object-chain` (non-classified exit).

## Where the failures are

Of the 17 super-linear results (11 time-blowout + 6 OOM), 16 are in the semantic phase or in a
class-5 reference graph. The one exception is Go msgpack's OOM on a big declared length, which is
the class-4 failure (length not checked before allocating). No class-1 parse phase produced a
super-linear result.

| Result | PoVs | Phase / class |
|---|---|---|
| Alias / merge bomb | PyYAML, yaml.v3, npm yaml (merge) | Semantic (resolution) |
| Substitution bomb | typesafe-config (OOM), pyhocon | Semantic (resolution) |
| Nested anyOf / allOf | gojsonschema ×2, go jsonschema ×2 (one OOM), networknt ×2 (one OOM) | Semantic (validation) |
| HashSet bomb | Kryo | Semantic (construction, `hashCode` over a DAG) |
| Composite glyph DAG | fontbox, sfnt, textlayout (OOM), typesetting (OOM) | Class 5 |
| Big declared length | Go msgpack (OOM) | Class 4 |

Stack overflow is not confined to the parse phase. From the Java/JS frames in `outputs/`:

- **Parse phase**: JEXL `Parser.*`, OGNL `OgnlParser.*`, Saxon `XPathParser.*`, POI
  `FormulaParser`, typesafe `ConfigParser.parseValue`, Velocity `StandardParser`, tomlj
  `TomlParser`/ANTLR lexer, graphql-js `Parser.parseSelectionSet`, protobuf-java `readGroup`
  (limit raised), msgpack-core `unpackValue`, cbor-x `read`, ion-js `_loadValue`, Kryo `*Serializer.read`.
- **Semantic phase**: Saxon `typeCheck` on *flat* arithmetic (flat input, left-deep tree), Velocity
  `SimpleNode.init` after a successful parse, npm yaml `composeNode`, tomlj `KeyVisitor`, everit
  `Visitor.visit`, titanium `ObjectExpansion.expand` / `TermDefinitionBuilder`, ajv `compileSchema`,
  FreeMarker `Environment.visit` (recursive macro).

The npm jsonld expansion overflows (×2) and ajv codegen (`schemaRefOrVal`, `addCodeArg`) are also
semantic-phase. That makes at least 17 of the 41 Java/JS stack overflows semantic-phase. The Python PoVs record only
`RecursionError` with no frames, so their 25 stack overflows are not yet split by phase.

## Case: PyYAML simple keys (class 2 lexer)

The scanner records each `[`, `{`, scalar, anchor, alias and tag as a possible simple key, one entry
per flow level (`scanner.py`, `possible_simple_keys`). Before every token it scans all entries
twice (`stale_possible_simple_keys`, `next_possible_simple_key`). Entries leave on `:`, on a newline,
or when more than 1024 chars old.

Scanner time for `[`×n `]`×n on one line (PyYAML 6.0.3, pure Python):

| depth | µs/byte |
|---:|---:|
| 256 | 17.6 |
| 1024 | 73.0 |
| 4096 | 126.7 |
| 32768 | 146.3 |
| same, newline-separated | 1.7 |

Quadratic up to depth ~1024, then linear with ~85× constant: the spec's 1024-char simple-key limit
acts as the guard. `{a: {a: …}}` is linear because each `a:` resolves its key at once. Through
`safe_load` the composer overflows at depth ~490, so the worst loadable input (repeated ~450-deep
nests on one line) is ~7× slower than a flat input of the same size, still linear. Not a finding;
it shows that the class-2 guarantee depends on the lexer.

## Obligations by class

| Class | Obligation on a correct loader | Source |
|---|---|---|
| 1–3 | Parse in O(n); bound depth or parse iteratively | Grammar class (convention) |
| 2 | Lexer lookahead bounded | Specification (YAML 1024-char simple-key limit) |
| 4 | Check every length/count against remaining input before allocating | Convention; final where enforced |
| 5 | Detect cycles; bound or memoise reference traversal | Purpose (no syntax bound exists) |
| 6 | Follow the spec algorithm's linear design | Specification (algorithmic) |
| 7 | — | Consumer supplies the schema |
| Semantic phase | Bound expansion (aliases, substitutions, `$ref`, contexts); memoise shared references | Purpose; specification requires the expansion but not its bound |

## Untested predictions

- **Regex matching** (not compiling): backtracking engines (`re`, regexp2, `java.util.regex` under
  JSON Schema `pattern`) blow up; RE2 family (re2j, Go regexp) stays linear.
- **Markdown inline** (class 6): unclosed `[` runs, mixed `*`/`_` delimiter runs (known cmark
  quadratic cases). Current PoVs don't target these.
- **PDF xref / page-tree cycles and object-stream reuse** (class 5).
- **ODF `number-columns-repeated` / `number-rows-repeated`** (class 4 count field); SODS survived to
  level 1.2M, so it is likely lazy or guarded.
- **GraphQL overlapping-fields validation**: fragment PoVs stall at levels 427–800 against 15k for
  nesting, which suggests polynomial growth that the blowout detector does not flag.

## Harness issues found

1. All 65 Python `pov/main.py` files report `perf_counter_ns() // 1000` (µs) labelled `ms`. The
   blowout classification is unaffected (log-time regression is scale-free), but the traces overstate
   times 1000×. For example, PyYAML level 488 reads "20,906ms" but took 20.9 ms.
2. `detect_time_blowout` in `build-analysis-summary.py` fits log(time) against level, so it detects
   exponential growth only. Polynomial growth needs a log–log fit.
