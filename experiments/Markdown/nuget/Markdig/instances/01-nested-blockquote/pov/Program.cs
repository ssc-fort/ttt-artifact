// PoV — Markdig, nested blockquote. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
using System.Text;
using Ttt.PovRunner;

// A blockquote nested n deep — `> > > … x` — so every `QuoteBlock` holds the next one: Markdig's
// ContainerBlock/Block pair is the composite, and both the block parser and the HTML renderer
// descend it once per level. Same payload family as the marked / commonmark-java / markdown-it-py /
// goldmark instances of this name.
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    return Encoding.UTF8.GetBytes(string.Concat(Enumerable.Repeat("> ", n)) + "x");
}

static void Consume(byte[] data)
{
    Markdig.Markdown.ToHtml(Encoding.UTF8.GetString(data));
}

return BoundedRunner.Run(args, Generate, Consume, "nested-blockquote-{0}.md");
