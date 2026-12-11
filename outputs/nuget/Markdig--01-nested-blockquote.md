# Markdig — 01-nested-blockquote

- **pov**: `Markdown/nuget/Markdig/instances/01-nested-blockquote/pov`
- **timestamp**: 2026-12-08T13:33:23+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 7119 started
input at level 7120 started
input at level 7121 started
input at level 7122 started
input at level 7123 started
input at level 7124 started
input at level 7125 started
input at level 7126 started
input at level 7127 started
input at level 7128 started
input at level 7129 started
input at level 7130 started
...
timeout reached
reached level 7130
consumer rejected generated inputs; first at level 128: ArgumentException
--- other exception stacktrace started here --- 
at input level 128 (consumption)
System.ArgumentException: Markdown elements in the input are too deeply nested - depth limit exceeded. Input is most likely not sensible or is a very large table.
   at Markdig.Helpers.ThrowHelper.<CheckDepthLimit>g__DepthLimitExceeded|19_0()
   at Markdig.Parsers.MarkdownParser.ProcessInlines(InlineProcessor inlineProcessor, MarkdownDocument document, Int32 maximumNestingDepth)
   at Markdig.Parsers.MarkdownParser.Parse(String text, MarkdownPipeline pipeline, MarkdownParserContext context)
   at Markdig.Markdown.ToHtml(String markdown, MarkdownPipeline pipeline, MarkdownParserContext context)
   at Program.<<Main>$>g__Consume|0_1(Byte[] data) in /Users/jens/Development/TTT2.0/experiments/Markdown/nuget/Markdig/instances/01-nested-blockquote/pov/Program.cs:line 21
   at Ttt.PovRunner.BoundedRunner.Escalate(Func`2 generate, Action`1 consume, RunState state) in /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/BoundedRunner.cs:line 169
--- other exception stacktrace ends here --- 
note: ArgumentException first seen at level 128 (consumption); earlier level(s) consumed cleanly
```
