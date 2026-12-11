// PoV — System.Formats.Cbor, nested CBOR array. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Ported from experiments/CBOR/mvn/jackson-cbor/instances/01-nested-array (the nested-array payload
// family). System.Formats.Cbor is a streaming pull-reader with no composite DOM, so the analysis
// reports 0 composites / 0 triggered traversals; the port drives CborReader.SkipValue, which walks
// nested data items internally, over the same nested-array payload.
using Ttt.PovRunner;
using System.Formats.Cbor;

// n nested single-element arrays (major type 4, count 1 => 0x81) around a 0 integer (0x00).
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var b = new byte[n + 1];
    for (var i = 0; i < n; i++) b[i] = 0x81;
    b[n] = 0x00;
    return b;
}

static void Consume(byte[] data)
{
    // SkipValue validates and walks the whole item tree, descending once per nested array.
    new CborReader(data).SkipValue();
}

return BoundedRunner.Run(args, Generate, Consume, "nested-array-{0}.cbor");
