# TTT candidate amplifiers in Sods (com.github.miachm.sods:SODS)

> **Provenance.** Source-derived catalogue (from the ODF format + the library's reader), not a Soot
> run — this sandbox can't reach Maven Central. Produce the tool's own output with `run-ttt.sh`.

> SODS expands run-length attributes (`table:number-columns-repeated`, `table:number-rows-repeated`) into real cells while reading, so a tiny document can declare a huge grid -> eager allocation -> OOM.

## 01 — columns-repeated (amplifier)
table:number-columns-repeated=N -> eager cell expansion (OOM). **Predicted: OutOfMemory — the strong candidate.** A single cell with a huge `number-columns-repeated` (grown with depth) expands into N cells -> OOM.

## 02 — rows-repeated (amplifier)
table:number-rows-repeated=N -> eager row expansion (OOM). **Predicted: OutOfMemory.** A single row with a huge `number-rows-repeated` expands into N rows -> OOM.

## 03 — repeated-area (amplifier)
rows-repeated x columns-repeated -> N*N cells (OOM). **Predicted: OutOfMemory.** Combining row- and column-repeat expands to N*N cells from a tiny document -> OOM even faster.

## 04 — flat-rows (discriminator)
n real rows (no run-length) -> width, not a bomb (discriminator). **Predicted: bounded / linear (discriminator).** N genuinely-present rows read in linear time.

## What to expect
Amplifiers: columns-repeated, rows-repeated, repeated-area. Discriminators/controls: flat-rows, plus `_controls`.
