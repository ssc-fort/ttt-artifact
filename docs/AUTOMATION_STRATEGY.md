# Automating payload construction from TTT analysis results

*Design notes / strategy menu.* The manual step in the prior work was: given the static
analysis output (a composite topology, a recursive traversal, a trigger), a human crafts an
input in the target format that instantiates the many-to-many object graph and activates the
traversal. This document sketches how to automate that step with an AI-in-the-loop generator
plus a generated, self-validating harness — and evaluates the six ideas in the brief.

## 1. Framing: this is worst-case input generation, not crash-finding

The target is an *algorithmic-complexity* (AC) bug: the input is well-formed and parses
successfully; the damage is disproportionate time/space. Two consequences drive the whole
design:

- **The oracle is quantitative, not a crash.** "Did it crash / sanitizer fire" (the bread and
  butter of AFL-style fuzzing) does not apply. We need a *cost* signal and a notion of
  "disproportionate."
- **The input must be deeply structured and usually *shared*.** The blow-up comes from a
  many-to-many object graph — nodes referenced by more than one parent (SerialDoS,
  `<use>`/`<g>`, YAML aliases/merge, PDF shared Kids). Byte-level mutation almost never
  discovers deep valid sharing; you need grammar/structure awareness.

So the spine of the approach is: **use the static analysis to pick the format construct that
induces the recursion + sharing, synthesise a depth-parameterised generator for it, and confirm
with a metamorphic cost-growth oracle under a hard runtime cap.** The AI's unique contribution is
the semantic leap from "class `MappingNode` / method `flatten` / trigger `Yaml.load`" to "YAML
merge keys with aliased anchors" — something coverage-guided fuzzers cannot invent.

## 2. The closed loop (architecture)

```
 TTT analysis (JSON)  ─►  (A) concept→grammar mapping  ─►  hypothesis:
                                                            "recursion via <production/construct>,
                                                             sharing via <alias/ref/merge/use>"
        ▲                                                         │
        │                                                         ▼
 (F) refine hypothesis  ◄──  (E) harness: run g(1..N) under      (B) synthesise g(n):
     from errors/curve         cap, record cost c(n), size s(n)      a depth-parameterised
                               ▲                                     generator for the format
                               │                                            │
                          (C) fitness = cost proxy                          ▼
                          (D) metamorphic oracle:                    valid input(n)
                              c(n) super-linear in n while s(n) linear
                                                    │ confirmed
                                                    ▼
                              (G) emit xshady-style PoV Maven project + generator
```

Everything below maps to a box, and to one of your six ideas.

## 3. Strategy A — map analysis concepts to grammar/format constructs (your idea 1)

Make the analyzer emit a machine-readable report (extend `Report` to JSON) with, per finding:
the composite `cont`/`comp`/intermediate types, the association field, the traversal method +
its recursion edge, and the trigger/entry API. Then map those to the **format grammar**:

- Obtain a grammar for the format (ANTLR grammars-v4 has PDF/YAML/SVG-as-XML; or the spec).
  Identify the **recursion-inducing production(s)** — non-terminals that (transitively) derive
  themselves: `mapping → … → mapping`, `element → … → element`, `dict → … → dict`. These are the
  syntactic image of the composite's self-edge (`cont <: comp`).
- Identify the **sharing/aliasing mechanism** — the format feature that lets one node be
  referenced by many parents, turning a tree into a DAG: YAML `&anchor`/`*alias` and `<<` merge;
  SVG `id` + `<use xlink:href>`; PDF indirect objects `N 0 R` shared in multiple `Kids`; XML
  entities. **This is the crux** and often *not* a grammar production but a semantic/name-binding
  feature — the AI has to recognise it from the spec. Without sharing you get linear nesting
  (mild); with sharing you get the many-to-many amplification the paper is about.
- Bind analysis types → constructs. Heuristic links: the composite container type name and the
  trigger method usually name the format concept (`COSDictionary`→ dict/PageTree;
  `MappingNode`→ mapping; SVG DOM `Node`→ element). The AI proposes the mapping; ambiguity is
  resolved empirically in the loop (does the generated input actually reach the traversal?).

Output of A: a **hypothesis** = (recursion construct, sharing mechanism, minimal skeleton).

## 4. Strategy B — synthesise a *depth-parameterised generator*, don't blind-fuzz (recommended primary)

Instead of searching byte space, have the AI write a small function `g(n) → bytes` that emits a
valid input whose nesting/sharing depth is `n` — exactly what `tools/gen_payloads.py` already
does by hand for the three samples. This is dramatically more sample-efficient than fuzzing and
makes the metamorphic oracle (D) trivial, because `n` is an explicit knob.

Why the AI is the right tool here: writing `g(n)` requires reading the spec + analysis and
understanding *semantics* (a valid anchor must be defined before referenced; a `<use>` must
point at an existing `id`; a Page Tree needs `/Count`). Feedback-repair closes the gap: run the
parser, read its error/exception, patch `g`. Two or three iterations usually suffice.

Deliverable: `g(n)` itself is part of the PoV (reviewers regenerate/scale it). Keep it tiny and
deterministic.

## 5. Strategy C — grammar/greybox fuzzing as the fallback (your idea 2, with a caveat)

When the construct is opaque (binary formats, unclear sharing, or the template can't reach the
traversal), fall back to fuzzing — but **not raw AFL**. AFL is byte-oriented and C-centric; for
a JVM library parsing a structured format it wastes almost all its budget on inputs that don't
parse. Better fits, roughly in order:

- **Jazzer** (libFuzzer for the JVM, actively maintained) — in-process, coverage-guided; write a
  `fuzzerTestOneInput` that feeds bytes to the trigger. Good when you already have a valid seed
  from (B) to mutate.
- **JQF / Zest** (Padhye & Sen) — coverage-guided *generator-based* PBT: you supply a structured
  generator (your `g` becomes a `Generator<T>` over a parameter source), and Zest mutates the
  *parameters*, preserving validity. This is the sweet spot for structured formats and dovetails
  with (B).
- **Kelinci** (AFL↔Java bridge) — if you specifically want AFL semantics.

Bias any of these toward the traversal: restrict coverage feedback / seed the corpus with the
skeleton from (A–B), and (critically) swap the objective from *coverage* to a *cost* signal (C/D)
— coverage plateaus quickly on these bugs; the interesting axis is *how much work per input*.
This is the SlowFuzz / PerfFuzz / Singularity / Badger lineage your related-work section already
cites; the twist here is that the static analysis tells the fuzzer *which* method's cost to
maximise, rather than global path length.

## 6. Strategy C′ — make the fitness a *deterministic cost proxy*, then confirm with time+space (your idea 3, strengthened)

Wall-clock time and heap size are the ground truth but are **noisy** (JIT warmup, GC, OS
scheduling), which makes them poor optimisation signals and flaky oracles. Recommended layering:

1. **Primary fitness = a deterministic work proxy tied to the TTT model.** Instrument the
   *traversal method* the analysis identified and count its invocations (or nodes visited),
   e.g. with a tiny Java agent / bytecode counter, or `-Xlog`, or an AspectJ/`ByteBuddy` hook on
   `COSParser.checkPagesDictionary` / `SVGOMElement.getCascadedXMLBase` / SnakeYAML's merge. This
   number is exact, reproducible, machine-independent, and *causally* the vulnerability — ideal
   for both the search gradient and the oracle. (This is essentially HotFuzz's "AJU"
   idea specialised to the analysis-selected method — see §11.)
2. **Secondary confirmation = wall-clock CPU time (`ThreadMXBean.getCurrentThreadCpuTime`) and
   allocated bytes (`com.sun.management.ThreadMXBean.getThreadAllocatedBytes`, JFR, or JOL on the
   retained graph).** Use medians over repeats; report both time and space since some instances
   (nested merges → stack overflow; shared sets → CPU) blow up on different axes.

Combine as a **Pareto pair (time, space)** rather than a single scalar so you don't hide a
space-only bug behind a time threshold.

## 7. Strategy D — metamorphic growth-curve oracle (your idea 4, the centrepiece)

This is the most robust and most *publishable* piece. Rather than an absolute threshold
("slow if > 5 s" — unportable), assert a **metamorphic relation over the depth parameter**:

> as `n` increases, `cost(g(n))` must grow super-linearly while `size(g(n))` grows (at most)
> linearly.

Concretely: sweep `n = 1..N`, fit `cost(n)`. Confirm if the growth is at least **polynomial of
degree ≥ 2** (log–log slope ≥ ~2 with high R²) or **exponential** (`log cost` linear in `n`),
*and* `size(n)` is linear. This:

- needs no magic constant and is hardware-independent (it's about the *shape* of growth);
- separates true AC bugs from constant-factor slowness (which is linear in `n`);
- yields a quantitative severity estimate (the fitted exponent / base) for the report;
- doubles as the **search fitness** (maximise the fitted exponent), unifying C/D.

Your `SerialDos` demo already exhibits the canonical signature (payload ~linear, `hashCode`
roughly doubling per level) — that run is a ready-made calibration oracle.

## 8. Strategy E — bounded, terminating evaluation (your idea 5)

- Run each trial in a **watchdog**: a separate thread (or better, a forked JVM) with a hard
  timeout; `-Xmx` capped low so space blow-ups surface fast as `OutOfMemoryError` and as a
  `StackOverflowError` for the nested-merge kind. Forking isolates OOM/SOF and prevents one trial
  from poisoning the next.
- Treat a timeout/OOM as a **right-censored** data point (`cost(n) ≥ cap`), not a failure. In the
  growth-curve fit, censoring at small `n` is *itself* strong evidence of blow-up — you often
  confirm from `n = 5,6,7 → cap` without ever running an expensive trial.
- Keep `N` small and rely on extrapolation; the whole confirmation should take seconds. Cache and
  early-stop once the relation is significant.

## 9. Strategy G — emit an xshady-style PoV Maven project (your idea 6)

Mirror the `xshady` convention so results are testable oracles and reviewable/refactorable:

- One folder per confirmed finding (`<lib>-<construct>-pov/` or `CVE-…/` if assigned), **standard
  Maven layout**, `pom.xml` declaring exactly the **vulnerable dependency** (reuse the `vuln-lib/`
  GAVs) plus JUnit 5.
- **A single test that passes iff the vulnerability is present**, guarded by `Assumptions`/JUnit
  preconditions for Java/OS so an unmet precondition *skips* (visible in surefire) rather than
  falsely failing — exactly xshady's "inspect surefire to ensure nothing was skipped" contract.
- The test embeds the metamorphic check: load/generate `g(n)` for a few `n`, run the trigger under
  the §8 watchdog, assert the §7 growth relation (or a censored-timeout witness at fixed depth for
  a simpler, faster variant).
- Commit `g(n)` (the generator) and a pinned sample payload under `src/test/resources/` so the PoV
  is reproducible and scalable. Optionally include SCA-tool reports as xshady does, to use the PoV
  as a soundness oracle for scanners.

A minimal test skeleton:

```java
@Test
void merge_bomb_is_superlinear() {
    Assumptions.assumeTrue(onSupportedRuntime());
    long[] cost = new long[N];
    for (int n = LO; n <= HI; n++) {
        byte[] input = Payloads.snakeYamlMergeBomb(n);           // g(n)
        cost[n] = Harness.runBounded(CAP, () -> new Yaml().load(new String(input)));
    }
    // passes iff cost grows super-linearly while |input| grows linearly
    assertTrue(GrowthOracle.isSuperLinear(sizes, cost, /*minDegree=*/2));
}
```

## 10. The AI-in-the-loop: an agentic generate-and-check pipeline

The novel part is treating input construction as an **agent loop** rather than a one-shot prompt:

1. **Read** the TTT JSON + the format spec/grammar; **hypothesise** recursion construct + sharing
   mechanism (Strategy A).
2. **Synthesise** `g(n)` and a harness (Strategy B/E).
3. **Run** the sweep; **observe** parser errors and the cost curve.
4. **Repair/refine**: if inputs don't parse, fix `g` from the exception; if they parse but cost is
   flat, the sharing mechanism is wrong → revise the hypothesis (e.g., switch from plain nesting
   to aliased sharing, or from `<g>` to `pattern/url()` in SVG).
5. **Confirm** with the metamorphic oracle; **emit** the PoV (Strategy G).

Bounded iterations (say ≤ 5), each cheap. This is where an LLM beats classical fuzzers: steps 1
and 4 are semantic. It also degrades gracefully — if the agent can't synthesise a generator, hand
its best seed to Zest/Jazzer (Strategy C) and let coverage+cost feedback take over.

## 11. Prior art to build on / evaluate against

Connect to (and benchmark against) the AC-DoS lineage, several already in the paper's related
work: **HotFuzz** (Blair et al., NDSS 2020) — micro-fuzzing Java methods for AC bugs using
"AJU"; the §6 deterministic cost-proxy is essentially analysis-*directed* micro-fuzzing.
**SlowFuzz** (CCS'17), **PerfFuzz** (ISSTA'18), **Singularity** (ESEC/FSE'18, recurrent
computation graphs), **Badger** (ISSTA'18, symbolic+fuzz), **WISE** (worst-case test gen). Your
own paper's future-work line ("micro-fuzz the recursive functions reported by the static
analysis") is exactly this pipeline; the metamorphic growth-curve oracle and the
static-analysis-*selected* cost target are the differentiators worth emphasising.

## 12. Assessment of the six ideas

1. **Concept→grammar mapping** — yes, essential, and the right first step; the subtlety is that
   the amplifier is usually a *sharing/name-binding* feature, not a grammar production. Emit the
   analysis as JSON to feed it.
2. **Grammar fuzzing / AFL** — right instinct, but prefer **Jazzer or JQF/Zest** over raw AFL for
   a JVM+structured-format target, and use it as *fallback* to the parametric generator, biased by
   the analysis and driven by a cost (not coverage) objective.
3. **Time + space fitness** — yes; strengthen it by making the *primary* signal a **deterministic
   work proxy** (traversal-invocation count) and keeping time/space as a Pareto confirmation to
   fight noise.
4. **Metamorphic (depth ↑ ⇒ runtime ↑)** — the strongest idea; formalise as a **growth-curve
   relation** (super-linear cost vs. linear size) that is both oracle and search fitness, with no
   magic threshold.
5. **Runtime cap** — yes; add **fork isolation + treat timeouts/OOM as right-censored** data, which
   often lets you confirm without any expensive run.
6. **xshady PoV project** — yes; adopt the testable-oracle convention (single test, Assumption
   guards, passes iff vulnerable), embed the metamorphic check, and ship `g(n)`.

## 13. Suggested MVP inside this repo

1. `--emit-json` on `TTTAnalysis` → machine-readable findings (composite/traversal/trigger + type
   names) for confirmed traversals.
2. A `harness/` module: `runBounded(cap, task)` (fork+watchdog), a `ByteBuddy`/agent
   traversal-invocation counter, and a `GrowthOracle.isSuperLinear(sizes, costs, minDegree)`.
3. Reuse the three existing `tools/gen_payloads.py` generators as the first `g(n)`s and the
   three `vuln-lib/` libraries as **ground truth** to calibrate the oracle end-to-end (known
   answers), then let the agent loop try to *rediscover* them from the analysis output.
4. A `pov-template/` that renders an xshady-style project from a confirmed finding.

Ethical note: everything here produces working DoS payloads — keep depths modest in committed
artifacts, gate execution behind caps, and follow responsible disclosure for anything confirmed
against a current library (as the paper did).
