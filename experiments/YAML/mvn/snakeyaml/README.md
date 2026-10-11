# snakeyaml (mvn) — YAML

snakeyaml — the de-facto YAML library for the JVM. TTT target: the recursive composer/constructor (Yaml.load -> Composer.composeNode -> constructObject). NOTE: SnakeYAML 2.x enforces a default **nesting depth limit (50)** and an **alias limit** via LoaderOptions, so the nested/alias PoVs below are expected to hit that guard (YAMLException, i.e. `other error`) rather than a StackOverflowError — a default DoS filter, cf. filters.md.
