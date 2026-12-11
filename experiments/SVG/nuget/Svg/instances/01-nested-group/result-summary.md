# 01 — nested-group

> **Status: input GENERATED (see input/); run NOT CAPTURED on this host — GDI+ unavailable.** Run the
> PoV on a host with GDI+/libgdiplus: `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**Not determined on this host.** Svg.NET depends on GDI+ (`System.Drawing.Common`). On this macOS/.NET
host it throws `Svg.SvgGdiPlusCannotBeLoadedException` at level 1 (libgdiplus not installed), so the
escalation cannot run. The committed PoV and inputs are ready to run on a GDI+-capable host (Windows,
or Linux/macOS with libgdiplus). The static analysis — which does not need GDI+ — did run and found
the nested-group parse recursion among 498 triggered traversals.

## 2. The TTT instance
- **Topology:** self-referential SVG group composite (`SvgGroup -> SvgElement` children).
- **Traversal (triggered):** `SvgDocument.Open` recursing once per nested `<g>`.
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.svg`): `<svg …>` + `<g>` × n + `</g>` × n + `</svg>`.

## 4. Harness results
Not captured on this host (GDI+ missing). On a GDI+-capable host the escalating runner
(`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`) emits one line per level as usual.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Svg 3.4.8 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested <g>; consume via SvgDocument.FromSvg<SvgDocument>
input/
  nested-group-{1..10}.svg
```
`cd pov && dotnet run -c Release` to escalate (needs GDI+), or `dotnet run -c Release -- --emit ../input`
to rewrite the committed payloads (generation does not need GDI+).
