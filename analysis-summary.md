# Analysis Summary

Auto-generated from `outputs/` by `build-analysis-summary.py` on 2026-10-12
(309 PoVs: 117 mvn + 65 pypi + 50 npm + 77 go). Do not edit by hand — re-run the script.

## Summaries

Counts by data format, result status and ecosystem.

### By ecosystem

| ecosystem | stackoverflow | out-of-memory | time-blowout | timeout | domain-error | other | build-fail | **total** |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| mvn | 29 | 3 | 3 | 75 | 6 | 1 |  | **117** |
| pypi | 25 |  | 2 | 28 | 10 |  |  | **65** |
| npm | 13 |  | 1 | 34 | 2 |  |  | **50** |
| go |  | 4 | 5 | 67 | 1 |  |  | **77** |
| **total** | **67** | **7** | **11** | **204** | **19** | **1** | **0** | **309** |

### Java / Maven (`mvn`) — by dataformat

| dataformat | stackoverflow | out-of-memory | time-blowout | timeout | domain-error | other | build-fail | **total** |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| ASN1 |  |  |  | 4 |  |  |  | **4** |
| CBOR |  |  |  | 7 | 1 |  |  | **8** |
| EL | 6 |  |  | 11 |  |  |  | **17** |
| GraphQL |  |  |  | 4 |  |  |  | **4** |
| HOCON | 2 | 1 |  | 1 | 1 |  |  | **5** |
| Ion |  |  |  | 4 |  |  |  | **4** |
| json-ld | 2 |  |  | 2 |  |  |  | **4** |
| JSONSchema | 2 | 1 | 1 | 4 | 2 |  |  | **10** |
| Kryo | 2 |  | 1 |  |  | 1 |  | **4** |
| Markdown | 1 |  |  | 7 |  |  |  | **8** |
| MessagePack | 2 | 1 |  |  |  |  |  | **3** |
| ODF |  |  |  | 8 |  |  |  | **8** |
| PDF |  |  |  | 2 |  |  |  | **2** |
| poi | 2 |  |  | 3 | 1 |  |  | **6** |
| Protobuf | 1 |  |  | 1 | 1 |  |  | **3** |
| Regex |  |  |  | 1 |  |  |  | **1** |
| SVG |  |  |  | 2 |  |  |  | **2** |
| Templating | 4 |  |  | 8 |  |  |  | **12** |
| TOML | 2 |  |  |  |  |  |  | **2** |
| TTF |  |  | 1 | 1 |  |  |  | **2** |
| XSLT-XPath | 3 |  |  | 1 |  |  |  | **4** |
| YAML |  |  |  | 4 |  |  |  | **4** |
| **total** | **29** | **3** | **3** | **75** | **6** | **1** | **0** | **117** |

### Python / PyPI (`pypi`) — by dataformat

| dataformat | stackoverflow | out-of-memory | time-blowout | timeout | domain-error | other | build-fail | **total** |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| ASN1 | 1 |  |  | 1 | 2 |  |  | **4** |
| CBOR |  |  |  | 3 | 1 |  |  | **4** |
| GraphQL | 1 |  |  | 3 |  |  |  | **4** |
| HOCON | 2 |  | 1 |  | 1 |  |  | **4** |
| Ion |  |  |  | 4 |  |  |  | **4** |
| json-ld | 3 |  |  | 1 |  |  |  | **4** |
| JSONSchema | 4 |  |  |  | 4 |  |  | **8** |
| Markdown |  |  |  | 4 |  |  |  | **4** |
| MessagePack |  |  |  | 1 | 1 |  |  | **2** |
| ODF |  |  |  | 2 |  |  |  | **2** |
| PDF | 2 |  |  | 1 |  |  |  | **3** |
| Pickle |  |  |  | 2 |  |  |  | **2** |
| Protobuf |  |  |  | 1 | 1 |  |  | **2** |
| Regex | 1 |  |  |  |  |  |  | **1** |
| SVG | 2 |  |  | 1 |  |  |  | **3** |
| Templating | 3 |  |  | 1 |  |  |  | **4** |
| TOML |  |  |  | 2 |  |  |  | **2** |
| XSLT-XPath | 4 |  |  |  |  |  |  | **4** |
| YAML | 2 |  | 1 | 1 |  |  |  | **4** |
| **total** | **25** | **0** | **2** | **28** | **10** | **0** | **0** | **65** |

### JavaScript / npm (`npm`) — by dataformat

| dataformat | stackoverflow | out-of-memory | time-blowout | timeout | domain-error | other | build-fail | **total** |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| CBOR | 2 |  |  | 1 | 1 |  |  | **4** |
| GraphQL | 1 |  |  | 3 |  |  |  | **4** |
| Ion | 3 |  |  | 1 |  |  |  | **4** |
| json-ld | 2 |  |  | 2 |  |  |  | **4** |
| JSON5 |  |  |  | 2 |  |  |  | **2** |
| JSONSchema | 3 |  |  | 1 |  |  |  | **4** |
| Markdown |  |  |  | 4 |  |  |  | **4** |
| MessagePack |  |  |  | 1 | 1 |  |  | **2** |
| OOXML |  |  |  | 1 |  |  |  | **1** |
| PDF |  |  |  | 2 |  |  |  | **2** |
| Protobuf |  |  |  | 2 |  |  |  | **2** |
| SVG |  |  |  | 2 |  |  |  | **2** |
| Templating |  |  |  | 2 |  |  |  | **2** |
| TOML |  |  |  | 3 |  |  |  | **3** |
| YAML | 2 |  | 1 | 7 |  |  |  | **10** |
| **total** | **13** | **0** | **1** | **34** | **2** | **0** | **0** | **50** |

### Go (`go`) — by dataformat

| dataformat | stackoverflow | out-of-memory | time-blowout | timeout | domain-error | other | build-fail | **total** |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| ASN1 |  |  |  | 4 |  |  |  | **4** |
| CBOR |  |  |  | 3 | 1 |  |  | **4** |
| EL |  |  |  | 4 |  |  |  | **4** |
| GraphQL |  |  |  | 4 |  |  |  | **4** |
| Ion |  |  |  | 4 |  |  |  | **4** |
| json-ld |  |  |  | 4 |  |  |  | **4** |
| JSONSchema |  | 1 | 3 | 4 |  |  |  | **8** |
| Markdown |  |  |  | 4 |  |  |  | **4** |
| MessagePack |  | 1 |  | 2 |  |  |  | **3** |
| PDF |  |  |  | 3 |  |  |  | **3** |
| Pickle |  |  |  | 2 |  |  |  | **2** |
| Protobuf |  |  |  | 2 |  |  |  | **2** |
| Regex |  |  |  | 2 |  |  |  | **2** |
| SVG |  |  |  | 6 |  |  |  | **6** |
| Templating |  |  |  | 6 |  |  |  | **6** |
| TOML |  |  |  | 2 |  |  |  | **2** |
| TTF |  | 2 | 1 |  |  |  |  | **3** |
| XSLT-XPath |  |  |  | 4 |  |  |  | **4** |
| YAML |  |  | 1 | 7 |  |  |  | **8** |
| **total** | **0** | **4** | **5** | **67** | **1** | **0** | **0** | **77** |

## Results

One row per PoV report in `outputs/`. The `issue` is derived from the report's `**result**` field.

| file format | ecosystem | pov report | issue |
| --- | --- | --- | --- |
| ASN1 | go | asn1--01-nested-sequence.md | timeout (reached level 40747) |
| ASN1 | go | asn1--02-nested-set.md | timeout (reached level 40730) |
| ASN1 | go | asn1--03-nested-tagged.md | timeout (reached level 40505) |
| ASN1 | go | asn1--04-flat-sequence.md | timeout (reached level 341783) |
| ASN1 | mvn | bouncycastle--01-nested-sequence.md | timeout (reached level 13938) |
| ASN1 | mvn | bouncycastle--02-nested-set.md | timeout (reached level 13912) |
| ASN1 | mvn | bouncycastle--03-nested-tagged.md | timeout (reached level 13824) |
| ASN1 | mvn | bouncycastle--04-flat-sequence.md | timeout (reached level 77599) |
| ASN1 | pypi | asn1crypto--01-nested-sequence.md | stackoverflow (deep recursion) |
| ASN1 | pypi | asn1crypto--02-nested-set.md | generated input rejected (starting at level 1,): ValueError |
| ASN1 | pypi | asn1crypto--03-nested-tagged.md | generated input rejected (starting at level 1,): ValueError |
| ASN1 | pypi | asn1crypto--04-flat-sequence.md | timeout (reached level 11806) |
| CBOR | go | cbor--01-nested-array.md | timeout (reached level 35); consumer rejected inputs from level 33 (*cbor.MaxNestedLevelError) |
| CBOR | go | cbor--02-nested-map.md | timeout (reached level 35); consumer rejected inputs from level 33 (*cbor.MaxNestedLevelError) |
| CBOR | go | cbor--03-big-length-string.md | generated input rejected (starting at level 1,): unexpected-EOF |
| CBOR | go | cbor--04-flat-array.md | timeout (reached level 35092057) |
| CBOR | mvn | jackson-dataformat-cbor--01-nested-array.md | timeout (reached level 1531164) |
| CBOR | mvn | jackson-dataformat-cbor--02-nested-map.md | timeout (reached level 17118) |
| CBOR | mvn | jackson-dataformat-cbor--03-big-length-string.md | generated input rejected (starting at level 1,): com.fasterxml.jackson.core.io.JsonEOFException |
| CBOR | mvn | jackson-dataformat-cbor--04-flat-array.md | timeout (reached level 4915801) |
| CBOR | mvn | jackson-dataformat-smile--01-nested-array.md | timeout (reached level 6791) |
| CBOR | mvn | jackson-dataformat-smile--02-nested-object.md | timeout (reached level 3509) |
| CBOR | mvn | jackson-dataformat-smile--03-shared-string-backrefs.md | timeout (reached level 212) |
| CBOR | mvn | jackson-dataformat-smile--04-flat-array.md | timeout (reached level 202) |
| CBOR | npm | cbor-x--01-nested-array.md | stackoverflow (deep recursion) |
| CBOR | npm | cbor-x--02-nested-map.md | stackoverflow (deep recursion) |
| CBOR | npm | cbor-x--03-big-length-string.md | generated input rejected (starting at level 1,): Error |
| CBOR | npm | cbor-x--04-flat-array.md | timeout |
| CBOR | pypi | cbor2--01-nested-array.md | timeout (reached level 179689) |
| CBOR | pypi | cbor2--02-nested-map.md | timeout (reached level 23046) |
| CBOR | pypi | cbor2--03-big-length-string.md | generated input rejected (starting at level 1,): CBORDecodeEOF |
| CBOR | pypi | cbor2--04-flat-array.md | timeout (reached level 18459462) |
| EL | go | expr--01-nested-parens.md | timeout (reached level 33223) |
| EL | go | expr--02-nested-list.md | timeout (reached level 10002); consumer rejected inputs from level 10000 (*file.Error) |
| EL | go | expr--03-nested-arithmetic.md | timeout (reached level 5002); consumer rejected inputs from level 5000 (*file.Error) |
| EL | go | expr--04-flat-arithmetic.md | timeout (reached level 5002); consumer rejected inputs from level 5000 (*file.Error) |
| EL | mvn | commons-jexl3--01-nested-parens.md | stackoverflow (deep recursion) |
| EL | mvn | commons-jexl3--02-nested-list.md | stackoverflow (deep recursion) |
| EL | mvn | commons-jexl3--03-nested-arithmetic.md | stackoverflow (deep recursion) |
| EL | mvn | commons-jexl3--04-flat-arithmetic.md | timeout (reached level 17653) |
| EL | mvn | mvel2--01-nested-parens.md | timeout (reached level 2371) |
| EL | mvn | mvel2--02-nested-list.md | timeout (reached level 6778) |
| EL | mvn | mvel2--03-nested-arithmetic.md | timeout (reached level 1623) |
| EL | mvn | mvel2--04-flat-arithmetic.md | timeout (reached level 17319) |
| EL | mvn | ognl--01-nested-parens.md | stackoverflow (deep recursion) |
| EL | mvn | ognl--02-nested-list.md | stackoverflow (deep recursion) |
| EL | mvn | ognl--03-nested-arithmetic.md | stackoverflow (deep recursion) |
| EL | mvn | ognl--04-flat-arithmetic.md | timeout (reached level 6557) |
| EL | mvn | ognl--05-nested-negation.md | timeout (reached level 3824) |
| EL | mvn | spring-expression--01-nested-parens.md | timeout (reached level 217526) |
| EL | mvn | spring-expression--02-nested-list.md | timeout (reached level 179949) |
| EL | mvn | spring-expression--03-nested-arithmetic.md | timeout (reached level 19795) |
| EL | mvn | spring-expression--04-flat-arithmetic.md | timeout (reached level 282959) |
| GraphQL | go | gqlparser--01-nested-query.md | timeout (reached level 9973) |
| GraphQL | go | gqlparser--02-nested-fragments.md | timeout (reached level 13454) |
| GraphQL | go | gqlparser--03-directive-overload.md | timeout (reached level 34296) |
| GraphQL | go | gqlparser--04-fragment-cycle.md | timeout (reached level 13713) |
| GraphQL | mvn | graphql-java--01-nested-query.md | timeout (reached level 15563) |
| GraphQL | mvn | graphql-java--02-nested-fragments.md | timeout (reached level 427) |
| GraphQL | mvn | graphql-java--03-directive-overload.md | timeout (reached level 59653) |
| GraphQL | mvn | graphql-java--04-fragment-cycle.md | timeout (reached level 439) |
| GraphQL | npm | graphql--01-nested-query.md | stackoverflow (deep recursion) |
| GraphQL | npm | graphql--02-nested-fragments.md | timeout |
| GraphQL | npm | graphql--03-directive-overload.md | timeout |
| GraphQL | npm | graphql--04-fragment-cycle.md | timeout |
| GraphQL | pypi | graphql-core--01-nested-query.md | stackoverflow (deep recursion) |
| GraphQL | pypi | graphql-core--02-nested-fragments.md | timeout (reached level 800) |
| GraphQL | pypi | graphql-core--03-directive-overload.md | timeout (reached level 4558) |
| GraphQL | pypi | graphql-core--04-fragment-cycle.md | timeout (reached level 534) |
| HOCON | mvn | typesafe-config--01-nested-object.md | stackoverflow (deep recursion) |
| HOCON | mvn | typesafe-config--02-nested-array.md | stackoverflow (deep recursion) |
| HOCON | mvn | typesafe-config--03-substitution-bomb.md | out of memory (combinatorial memory explosion) |
| HOCON | mvn | typesafe-config--04-substitution-cycle.md | generated input rejected (starting at level 1,): com.typesafe.config.ConfigException$UnresolvedSubstitution |
| HOCON | mvn | typesafe-config--05-delayed-merge.md | timeout (reached level 2169) |
| HOCON | pypi | pyhocon--01-nested-object.md | stackoverflow (deep recursion) |
| HOCON | pypi | pyhocon--02-nested-array.md | stackoverflow (deep recursion) |
| HOCON | pypi | pyhocon--03-substitution-bomb.md | time-blowout (combinatorial time explosion, ~2.9x/level) |
| HOCON | pypi | pyhocon--04-substitution-cycle.md | generated input rejected (starting at level 1,): ConfigSubstitutionException |
| Ion | go | ion-go--01-nested-list.md | timeout (reached level 8568) |
| Ion | go | ion-go--02-nested-struct.md | timeout (reached level 4750) |
| Ion | go | ion-go--03-nested-sexp.md | timeout (reached level 8591) |
| Ion | go | ion-go--04-wide-struct.md | timeout (reached level 2005) |
| Ion | mvn | amazon-ion--01-nested-list.md | timeout (reached level 40807) |
| Ion | mvn | amazon-ion--02-nested-struct.md | timeout (reached level 32629) |
| Ion | mvn | amazon-ion--03-nested-sexp.md | timeout (reached level 46486) |
| Ion | mvn | amazon-ion--04-wide-struct.md | timeout (reached level 30249) |
| Ion | npm | ion-js--01-nested-list.md | stackoverflow (deep recursion) |
| Ion | npm | ion-js--02-nested-struct.md | stackoverflow (deep recursion) |
| Ion | npm | ion-js--03-nested-sexp.md | stackoverflow (deep recursion) |
| Ion | npm | ion-js--04-wide-struct.md | timeout |
| Ion | pypi | ion-python--01-nested-list.md | timeout (reached level 6176) |
| Ion | pypi | ion-python--02-nested-struct.md | timeout (reached level 8752) |
| Ion | pypi | ion-python--03-nested-sexp.md | timeout (reached level 6061) |
| Ion | pypi | ion-python--04-wide-struct.md | timeout (reached level 1333) |
| json-ld | go | json-gold--01-nested-node-expansion.md | timeout (reached level 10003); consumer rejected inputs from level 10001 (*json.SyntaxError) |
| json-ld | go | json-gold--02-nested-scoped-contexts.md | timeout (reached level 3910) |
| json-ld | go | json-gold--03-term-definition-chain.md | timeout (reached level 8328) |
| json-ld | go | json-gold--04-framing-cycle.md | timeout (reached level 8380) |
| json-ld | mvn | titanium-json-ld--01-nested-node-expansion.md | stackoverflow (deep recursion) |
| json-ld | mvn | titanium-json-ld--02-nested-scoped-contexts.md | timeout (reached level 1010) |
| json-ld | mvn | titanium-json-ld--03-term-definition-chain.md | stackoverflow (deep recursion) |
| json-ld | mvn | titanium-json-ld--04-framing-cycle.md | timeout (reached level 4843) |
| json-ld | npm | jsonld--01-nested-node-expansion.md | stackoverflow (deep recursion) |
| json-ld | npm | jsonld--02-nested-scoped-contexts.md | stackoverflow (deep recursion) |
| json-ld | npm | jsonld--03-term-definition-chain.md | timeout |
| json-ld | npm | jsonld--04-framing-cycle.md | timeout |
| json-ld | pypi | pyld--01-nested-node-expansion.md | stackoverflow (deep recursion) |
| json-ld | pypi | pyld--02-nested-scoped-contexts.md | timeout (reached level 124) |
| json-ld | pypi | pyld--03-term-definition-chain.md | stackoverflow (deep recursion) |
| json-ld | pypi | pyld--04-framing-cycle.md | stackoverflow (deep recursion) |
| JSON5 | npm | json5--01-nested-array.md | timeout |
| JSON5 | npm | json5--02-nested-object.md | timeout |
| JSONSchema | go | gojsonschema--01-recursive-ref.md | timeout (reached level 7507) |
| JSONSchema | go | gojsonschema--02-nested-anyof.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| JSONSchema | go | gojsonschema--03-deep-nested.md | timeout (reached level 4259) |
| JSONSchema | go | gojsonschema--04-nested-allof.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| JSONSchema | go | jsonschema--01-recursive-ref.md | timeout (reached level 6047) |
| JSONSchema | go | jsonschema--02-nested-anyof.md | out of memory (combinatorial memory explosion) |
| JSONSchema | go | jsonschema--03-deep-nested.md | timeout (reached level 638) |
| JSONSchema | go | jsonschema--04-nested-allof.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| JSONSchema | mvn | everit-json-schema--01-recursive-ref.md | stackoverflow (deep recursion) |
| JSONSchema | mvn | everit-json-schema--02-nested-anyof.md | generated input rejected (starting at level 1,): org.everit.json.schema.ValidationException |
| JSONSchema | mvn | everit-json-schema--03-deep-nested.md | timeout (reached level 2345) |
| JSONSchema | mvn | everit-json-schema--04-redos-pattern.md | generated input rejected (starting at level 1,): org.everit.json.schema.ValidationException |
| JSONSchema | mvn | everit-json-schema--05-nested-array-items.md | stackoverflow (deep recursion) |
| JSONSchema | mvn | networknt-json-schema-validator--01-recursive-ref.md | timeout (reached level 11515) |
| JSONSchema | mvn | networknt-json-schema-validator--02-nested-anyof.md | out of memory (combinatorial memory explosion) |
| JSONSchema | mvn | networknt-json-schema-validator--03-deep-nested.md | timeout (reached level 6924) |
| JSONSchema | mvn | networknt-json-schema-validator--04-redos-pattern.md | timeout (reached level 4129) |
| JSONSchema | mvn | networknt-json-schema-validator--05-nested-allof.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| JSONSchema | npm | ajv--01-recursive-ref.md | timeout |
| JSONSchema | npm | ajv--02-nested-anyof.md | stackoverflow (deep recursion) |
| JSONSchema | npm | ajv--03-deep-nested.md | stackoverflow (deep recursion) |
| JSONSchema | npm | ajv--04-nested-allof.md | stackoverflow (deep recursion) |
| JSONSchema | pypi | fastjsonschema--01-recursive-ref.md | stackoverflow (deep recursion) |
| JSONSchema | pypi | fastjsonschema--02-nested-anyof.md | generated input rejected (starting at level 1,): JsonSchemaValueException |
| JSONSchema | pypi | fastjsonschema--03-deep-nested.md | stackoverflow (deep recursion) |
| JSONSchema | pypi | fastjsonschema--04-redos-pattern.md | generated input rejected (starting at level 1,): JsonSchemaValueException |
| JSONSchema | pypi | jsonschema--01-recursive-ref.md | stackoverflow (deep recursion) |
| JSONSchema | pypi | jsonschema--02-nested-anyof.md | generated input rejected (starting at level 1,): ValidationError |
| JSONSchema | pypi | jsonschema--03-deep-nested.md | stackoverflow (deep recursion) |
| JSONSchema | pypi | jsonschema--04-redos-pattern.md | generated input rejected (starting at level 1,): ValidationError |
| Kryo | mvn | kryo--01-nested-collection.md | stackoverflow (deep recursion) |
| Kryo | mvn | kryo--02-nested-map.md | stackoverflow (deep recursion) |
| Kryo | mvn | kryo--03-object-chain.md | other (rc=1) — non-classified exit |
| Kryo | mvn | kryo--04-hashset-bomb.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| Markdown | go | goldmark--01-nested-blockquote.md | timeout (reached level 7076) |
| Markdown | go | goldmark--02-nested-brackets.md | timeout (reached level 6020) |
| Markdown | go | goldmark--03-nested-emphasis.md | timeout (reached level 45388) |
| Markdown | go | goldmark--04-wide-paragraphs.md | timeout (reached level 21245) |
| Markdown | mvn | commonmark--01-nested-blockquote.md | timeout (reached level 70532) |
| Markdown | mvn | commonmark--02-nested-brackets.md | timeout (reached level 29028) |
| Markdown | mvn | commonmark--03-nested-emphasis.md | timeout (reached level 18065) |
| Markdown | mvn | commonmark--04-wide-paragraphs.md | timeout (reached level 23980) |
| Markdown | mvn | flexmark--01-nested-blockquote.md | timeout (reached level 22767) |
| Markdown | mvn | flexmark--02-nested-brackets.md | timeout (reached level 41718) |
| Markdown | mvn | flexmark--03-nested-emphasis.md | stackoverflow (deep recursion) |
| Markdown | mvn | flexmark--04-wide-paragraphs.md | timeout (reached level 18889) |
| Markdown | npm | marked--01-nested-blockquote.md | timeout |
| Markdown | npm | marked--02-nested-brackets.md | timeout |
| Markdown | npm | marked--03-nested-emphasis.md | timeout |
| Markdown | npm | marked--04-wide-paragraphs.md | timeout |
| Markdown | pypi | markdown-it-py--01-nested-blockquote.md | timeout (reached level 49500) |
| Markdown | pypi | markdown-it-py--02-nested-brackets.md | timeout (reached level 4516) |
| Markdown | pypi | markdown-it-py--03-nested-emphasis.md | timeout (reached level 7351) |
| Markdown | pypi | markdown-it-py--04-wide-paragraphs.md | timeout (reached level 4507) |
| MessagePack | go | msgpack--01-nested-array.md | timeout (reached level 14756) |
| MessagePack | go | msgpack--02-nested-map.md | timeout (reached level 10521) |
| MessagePack | go | msgpack--03-big-length-array.md | out of memory (combinatorial memory explosion) |
| MessagePack | mvn | msgpack-core--01-nested-array.md | stackoverflow (deep recursion) |
| MessagePack | mvn | msgpack-core--02-nested-map.md | stackoverflow (deep recursion) |
| MessagePack | mvn | msgpack-core--03-big-length-array.md | out of memory (combinatorial memory explosion) |
| MessagePack | npm | msgpack--01-nested-array.md | timeout |
| MessagePack | npm | msgpack--02-big-length-array.md | generated input rejected: RangeError |
| MessagePack | pypi | msgpack--01-nested-array.md | timeout (reached level 31024) |
| MessagePack | pypi | msgpack--02-big-length-array.md | generated input rejected (starting at level 1,): ValueError |
| ODF | mvn | odfdom-java--01-nested-list.md | timeout (reached level 2872) |
| ODF | mvn | odfdom-java--02-nested-section.md | timeout (reached level 4516) |
| ODF | mvn | odfdom-java--03-nested-span.md | timeout (reached level 3335) |
| ODF | mvn | odfdom-java--04-wide-paragraphs.md | timeout (reached level 13487) |
| ODF | mvn | sods--01-columns-repeated.md | timeout (reached level 1274907) |
| ODF | mvn | sods--02-rows-repeated.md | timeout (reached level 1268373) |
| ODF | mvn | sods--03-repeated-area.md | timeout (reached level 1257895) |
| ODF | mvn | sods--04-flat-rows.md | timeout (reached level 454) |
| ODF | pypi | odfpy--01-nested-list.md | timeout (reached level 25184) |
| ODF | pypi | odfpy--02-wide-paragraphs.md | timeout (reached level 4486) |
| OOXML | npm | exceljs--01-wide-csv-rows.md | timeout |
| PDF | go | pdfcpu--01-nested-array.md | timeout (reached level 59337) |
| PDF | go | pdfcpu--02-nested-dict.md | timeout (reached level 1186) |
| PDF | go | pdfcpu--03-wide-array.md | timeout (reached level 2406) |
| PDF | mvn | pdfbox--01-nested-array.md | timeout (reached level 68534) |
| PDF | mvn | pdfbox--02-wide-array.md | timeout (reached level 3465) |
| PDF | npm | pdf-lib--01-nested-array.md | timeout |
| PDF | npm | pdf-lib--02-wide-array.md | timeout |
| PDF | pypi | pypdf--01-nested-array.md | stackoverflow (deep recursion) |
| PDF | pypi | pypdf--02-nested-dict.md | stackoverflow (deep recursion) |
| PDF | pypi | pypdf--03-wide-array.md | timeout (reached level 813) |
| Pickle | go | gopickle--01-nested-list.md | timeout (reached level 36236) |
| Pickle | go | gopickle--02-nested-dict.md | timeout (reached level 9677) |
| Pickle | pypi | pickle--01-nested-list.md | timeout (reached level 56436) |
| Pickle | pypi | pickle--02-nested-dict.md | timeout (reached level 13296) |
| poi | mvn | apache-poi--01-formula-dependency-graph.md | timeout (reached level 2790) |
| poi | mvn | apache-poi--02-nested-formula.md | stackoverflow (deep recursion) |
| poi | mvn | apache-poi--03-group-shape-tree.md | timeout (reached level 1141) |
| poi | mvn | apache-poi--04-ole2-poifs-block-chains.md | generated input rejected (starting at level 1,): java.lang.IllegalStateException |
| poi | mvn | apache-poi--05-escher-record-tree.md | timeout (reached level 11604) |
| poi | mvn | apache-poi--06-opc-relationship-graph.md | stackoverflow (deep recursion) |
| Protobuf | go | protobuf--01-nested-groups.md | timeout (reached level 10004); consumer rejected inputs from level 10002 (*errors.prefixError) |
| Protobuf | go | protobuf--02-wide-fields.md | timeout (reached level 11055) |
| Protobuf | mvn | protobuf-java--01-nested-groups.md | generated input rejected (starting at level 1,): com.google.protobuf.InvalidProtocolBufferException |
| Protobuf | mvn | protobuf-java--02-raised-limit.md | stackoverflow (deep recursion) |
| Protobuf | mvn | protobuf-java--03-wide-fields.md | timeout (reached level 17309) |
| Protobuf | npm | protobufjs--01-nested-groups.md | timeout |
| Protobuf | npm | protobufjs--02-wide-fields.md | timeout |
| Protobuf | pypi | protobuf--01-nested-groups.md | generated input rejected (starting at level 1,): DecodeError |
| Protobuf | pypi | protobuf--02-wide-fields.md | timeout (reached level 17277) |
| Regex | go | regexp--01-nested-groups-compile.md | timeout (reached level 1002); consumer rejected inputs from level 1000 (*syntax.Error) |
| Regex | go | regexp2--01-nested-groups-compile.md | timeout (reached level 15504) |
| Regex | mvn | re2j--01-nested-groups-compile.md | timeout (reached level 14851) |
| Regex | pypi | re--01-nested-groups-compile.md | stackoverflow (deep recursion) |
| SVG | go | canvas--01-nested-groups.md | timeout (reached level 5676) |
| SVG | go | canvas--02-nested-svg.md | timeout (reached level 5582) |
| SVG | go | canvas--03-wide-rects.md | timeout (reached level 1976) |
| SVG | go | oksvg--01-nested-groups.md | timeout (reached level 4801) |
| SVG | go | oksvg--02-nested-svg.md | timeout (reached level 4357) |
| SVG | go | oksvg--03-wide-rects.md | timeout (reached level 2725) |
| SVG | mvn | batik--01-nested-groups.md | timeout (reached level 4806) |
| SVG | mvn | batik--02-wide-rects.md | timeout (reached level 2362) |
| SVG | npm | svgson--01-nested-groups.md | timeout |
| SVG | npm | svgson--02-wide-rects.md | timeout |
| SVG | pypi | svgelements--01-nested-groups.md | stackoverflow (deep recursion) |
| SVG | pypi | svgelements--02-nested-svg.md | stackoverflow (deep recursion) |
| SVG | pypi | svgelements--03-wide-rects.md | timeout (reached level 325) |
| Templating | go | pongo2--01-nested-directives.md | timeout (reached level 10200) |
| Templating | go | pongo2--02-nested-interpolation.md | timeout (reached level 11231) |
| Templating | go | pongo2--03-recursive-macro.md | timeout (reached level 10773) |
| Templating | go | text-template--01-nested-if.md | timeout (reached level 12931) |
| Templating | go | text-template--02-nested-parens.md | timeout (reached level 10003); consumer rejected inputs from level 10001 (pov:1:-max-expression-depth-exceeded) |
| Templating | go | text-template--03-wide-interpolation.md | timeout (reached level 1824) |
| Templating | mvn | freemarker--01-nested-directives.md | timeout (reached level 4101) |
| Templating | mvn | freemarker--02-nested-interpolation.md | timeout (reached level 4524) |
| Templating | mvn | freemarker--03-recursive-macro.md | stackoverflow (deep recursion) |
| Templating | mvn | freemarker--04-wide-interpolation.md | timeout (reached level 30837) |
| Templating | mvn | handlebars--01-nested-if.md | timeout (reached level 3140) |
| Templating | mvn | handlebars--02-nested-each.md | timeout (reached level 3024) |
| Templating | mvn | handlebars--03-nested-subexpression.md | timeout (reached level 3469) |
| Templating | mvn | handlebars--04-wide-mustache.md | timeout (reached level 5101) |
| Templating | mvn | velocity--01-nested-if.md | stackoverflow (deep recursion) |
| Templating | mvn | velocity--02-nested-foreach.md | stackoverflow (deep recursion) |
| Templating | mvn | velocity--03-nested-parens.md | stackoverflow (deep recursion) |
| Templating | mvn | velocity--04-recursive-macro.md | timeout (reached level 1858960) |
| Templating | npm | handlebars--01-nested-blocks-parse.md | timeout |
| Templating | npm | handlebars--02-nested-blocks-precompile.md | timeout |
| Templating | pypi | jinja2--01-nested-directives.md | stackoverflow (deep recursion) |
| Templating | pypi | jinja2--02-nested-interpolation.md | stackoverflow (deep recursion) |
| Templating | pypi | jinja2--03-recursive-macro.md | stackoverflow (deep recursion) |
| Templating | pypi | jinja2--04-wide-interpolation.md | timeout (reached level 4618) |
| TOML | go | toml--01-nested-array.md | timeout (reached level 23629) |
| TOML | go | toml--02-nested-inline-table.md | timeout (reached level 1648) |
| TOML | mvn | tomlj--01-nested-array.md | stackoverflow (deep recursion) |
| TOML | mvn | tomlj--02-nested-inline-table.md | stackoverflow (deep recursion) |
| TOML | npm | smol-toml--01-nested-array.md | timeout |
| TOML | npm | smol-toml--02-nested-inline-table.md | timeout |
| TOML | npm | smol-toml--03-wide-table.md | timeout |
| TOML | pypi | tomlkit--01-nested-array.md | timeout (reached level 253602) |
| TOML | pypi | tomlkit--02-nested-inline-table.md | timeout (reached level 147491) |
| TTF | go | sfnt--01-composite-glyph-dag.md | time-blowout (combinatorial time explosion, ~7.7x/level); consumer rejected inputs from level 8 (unsupported-compound-glyph) |
| TTF | go | textlayout--01-composite-glyph-dag.md | out of memory (combinatorial memory explosion) |
| TTF | go | typesetting--01-composite-glyph-dag.md | out of memory (combinatorial memory explosion) |
| TTF | mvn | fontbox--01-composite-glyph-dag.md | time-blowout (combinatorial time explosion, ~6.0x/level) |
| TTF | mvn | fontbox--02-composite-glyph-width.md | timeout (reached level 32) |
| XSLT-XPath | go | xpath--01-nested-parens.md | timeout (reached level 202); consumer rejected inputs from level 200 (the-xpath-query-is-too-complex(depth->-200)) |
| XSLT-XPath | go | xpath--02-nested-predicate.md | timeout (reached level 202); consumer rejected inputs from level 200 (the-xpath-query-is-too-complex(depth->-200)) |
| XSLT-XPath | go | xpath--03-nested-arithmetic.md | timeout (reached level 202); consumer rejected inputs from level 200 (the-xpath-query-is-too-complex(depth->-200)) |
| XSLT-XPath | go | xpath--04-flat-arithmetic.md | timeout (reached level 1026); consumer rejected inputs from level 1024 (the-xpath-expressions-is-too-complex) |
| XSLT-XPath | mvn | saxon-he--01-nested-parens.md | stackoverflow (deep recursion) |
| XSLT-XPath | mvn | saxon-he--02-nested-predicate.md | timeout (reached level 1243) |
| XSLT-XPath | mvn | saxon-he--03-nested-arithmetic.md | stackoverflow (deep recursion) |
| XSLT-XPath | mvn | saxon-he--04-flat-arithmetic.md | stackoverflow (deep recursion) |
| XSLT-XPath | pypi | elementpath--01-nested-parens.md | stackoverflow (deep recursion) |
| XSLT-XPath | pypi | elementpath--02-nested-predicate.md | stackoverflow (deep recursion) |
| XSLT-XPath | pypi | elementpath--03-nested-arithmetic.md | stackoverflow (deep recursion) |
| XSLT-XPath | pypi | elementpath--04-flat-arithmetic.md | stackoverflow (deep recursion) |
| YAML | go | go-yaml--01-nested-sequence.md | timeout (reached level 9708) |
| YAML | go | go-yaml--02-nested-mapping.md | timeout (reached level 5002); consumer rejected inputs from level 5000 (exceeded-max-depth) |
| YAML | go | go-yaml--03-alias-bomb.md | timeout (reached level 4523) |
| YAML | go | go-yaml--04-flat-sequence.md | timeout (reached level 16047) |
| YAML | go | yaml.v3--01-nested-sequence.md | timeout (reached level 10003); consumer rejected inputs from level 10001 (exceeded-max-depth-of-10000) |
| YAML | go | yaml.v3--02-nested-mapping.md | timeout (reached level 10003); consumer rejected inputs from level 10001 (exceeded-max-depth-of-10000) |
| YAML | go | yaml.v3--03-alias-bomb.md | time-blowout (combinatorial time explosion, ~1.9x/level); consumer rejected inputs from level 10 (document-contains-excessive-aliasing) |
| YAML | go | yaml.v3--04-flat-sequence.md | timeout (reached level 20210) |
| YAML | mvn | snakeyaml--01-nested-sequence.md | timeout (reached level 17110) |
| YAML | mvn | snakeyaml--02-nested-mapping.md | timeout (reached level 210592) |
| YAML | mvn | snakeyaml--03-alias-bomb.md | timeout (reached level 62357) |
| YAML | mvn | snakeyaml--04-flat-sequence.md | timeout (reached level 19161) |
| YAML | npm | js-yaml--01-nested-flow-sequence.md | timeout |
| YAML | npm | js-yaml--02-nested-flow-mapping.md | timeout |
| YAML | npm | js-yaml--03-alias-bomb.md | timeout |
| YAML | npm | js-yaml--04-flat-sequence.md | timeout |
| YAML | npm | yaml--01-nested-flow-sequence.md | stackoverflow (deep recursion) |
| YAML | npm | yaml--02-nested-flow-mapping.md | stackoverflow (deep recursion) |
| YAML | npm | yaml--03-alias-bomb.md | timeout |
| YAML | npm | yaml--04-flat-sequence.md | timeout |
| YAML | npm | yaml--05-merge-alias-bomb.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| YAML | npm | yaml--06-wide-mapping.md | timeout |
| YAML | pypi | pyyaml--01-nested-sequence.md | stackoverflow (deep recursion) |
| YAML | pypi | pyyaml--02-nested-mapping.md | stackoverflow (deep recursion) |
| YAML | pypi | pyyaml--03-alias-bomb.md | time-blowout (combinatorial time explosion, ~2.0x/level) |
| YAML | pypi | pyyaml--04-flat-sequence.md | timeout (reached level 4085) |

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
