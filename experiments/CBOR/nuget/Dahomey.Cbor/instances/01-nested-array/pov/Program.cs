// PoV — Dahomey.Cbor, nested CBOR array. Uses the shared NuGet harness (ttt/nuget/Ttt.PovRunner):
// generate g(n), consume, one line per level until the consumer dies or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Ported from experiments/CBOR/mvn/jackson-cbor/instances/01-nested-array (the nested-array payload
// family). Dahomey.Cbor is type-driven, so the analysis reports no triggered traversal from its
// Deserialize entry (the converter is chosen at runtime by the target type); the port deserializes
// into the DOM array root CborArray, whose converter descends arbitrary CBOR, to drive the nesting.
using Ttt.PovRunner;
using Dahomey.Cbor;
using Dahomey.Cbor.ObjectModel;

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
    // Deserialize into the CBOR DOM array root: Dahomey's CborArray converter walks arbitrary CBOR,
    // descending once per nested array.
    Cbor.Deserialize<CborArray>(data);
}

return BoundedRunner.Run(args, Generate, Consume, "nested-array-{0}.cbor");
