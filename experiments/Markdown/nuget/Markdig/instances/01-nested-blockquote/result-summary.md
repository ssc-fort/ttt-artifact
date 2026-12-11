# 01 — nested-blockquote

> **Status: input GENERATED (see input/); run GUARDED — no DoS.** Run the PoV with
> `cd pov && TTT_TIMEOUT=30 dotnet run -c Release`.

## 1. Is this a DoS vulnerability?
**No — guarded.** The deeply nested blockquote is rejected at depth 128 with a caught
`System.ArgumentException: Markdown elements in the input are too deeply nested - depth limit
exceeded`. Markdig caps nesting depth, so neither a `StackOverflowException` nor a hang occurs; levels
1–127 consume cleanly.

## 2. The TTT instance
- **Topology:** `Markdig.Syntax.ContainerBlock -> Markdig.Syntax.Block` (collection).
- **Traversal (triggered):** `RendererBase.WriteChildren(ContainerBlock)`, reachable from
  `Markdig.Markdown.ToHtml`.
- **Trigger / guard:** Markdig 1.6.0 enforces a maximum nesting depth (128).
- **Provenance:** `ttt` — built from this loader's own analysis (`results/ttt-analysis.txt`).

## 3. The generated input `g(n)`
Text — committed under `input/` (`.md`): `> ` repeated `n` times before `x`, i.e. `n` nested
blockquotes.

## 4. Harness results
Escalating runner (`pov/Program.cs`, shared harness `ttt/nuget/Ttt.PovRunner`): generate/consume, one
line per level. Levels 1–127 consume cleanly; level 128 onward throws the guard exception.

## 5. PoV project structure (this folder)
```
pov/
  pov.csproj      pins Markdig 1.6.0 + the shared Ttt.PovRunner harness
  Program.cs      escalating runner: g(n) nested blockquote; consume via Markdig.Markdown.ToHtml
input/
  nested-blockquote-{1..10}.md
```
`cd pov && dotnet run -c Release` to escalate, or `dotnet run -c Release -- --emit ../input` to
rewrite the committed payloads.
