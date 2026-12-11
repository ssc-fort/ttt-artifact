// PoV — protobuf-net, nested length-delimited sub-messages. Uses the shared NuGet harness
// (ttt/nuget/Ttt.PovRunner): generate g(n), consume, one line per level until the consumer dies or the
// watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// Built from the .NET TTT finding for this loader (results/ttt-analysis.txt): the recursive
// SubItemSerializer -> MetaType composite and the ProtoReader.Merge / State.ReadAny sub-item
// traversal reachable from Serializer.Deserialize. A length-delimited field-1 sub-message
// (tag 0x0a) nested n deep is deserialized into a self-referential [ProtoContract] type, so the
// reader descends once per nested sub-message. (Protobuf nested-container family, like the
// Google.Protobuf nested-groups instances but on protobuf-net's length-delimited sub-message path.)
using Ttt.PovRunner;
using ProtoBuf;

// Varint encoding of a non-negative length.
static byte[] Varint(int v)
{
    var outp = new List<byte>();
    var u = (uint)v;
    do { var b = (byte)(u & 0x7f); u >>= 7; if (u != 0) b |= 0x80; outp.Add(b); } while (u != 0);
    return outp.ToArray();
}

// `level` nested length-delimited sub-messages on field 1 (tag 0x0a). Headers computed innermost-out
// and joined once, so generation is O(n).
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    var payload = Array.Empty<byte>();          // innermost Node is empty
    for (var i = 0; i < n; i++)
    {
        var len = Varint(payload.Length);
        var framed = new byte[1 + len.Length + payload.Length];
        framed[0] = 0x0a;                        // field 1, wire type 2 (length-delimited)
        Array.Copy(len, 0, framed, 1, len.Length);
        Array.Copy(payload, 0, framed, 1 + len.Length, payload.Length);
        payload = framed;
    }
    return payload;
}

static void Consume(byte[] data)
{
    using var ms = new MemoryStream(data);
    // Deserialize walks the nested sub-messages, descending once per level.
    Serializer.Deserialize<Node>(ms);
}

return BoundedRunner.Run(args, Generate, Consume, "nested-submessages-{0}.pb");

// A self-referential protobuf message: field 1 is another Node.
[ProtoContract]
public class Node
{
    [ProtoMember(1)]
    public Node? Child { get; set; }
}
