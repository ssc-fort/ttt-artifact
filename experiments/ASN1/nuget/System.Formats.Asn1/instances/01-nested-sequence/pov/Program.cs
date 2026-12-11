// PoV — System.Formats.Asn1 (runtime ASN.1 reader), nested DER SEQUENCE. Uses the shared NuGet
// harness (ttt/nuget/Ttt.PovRunner): generate g(n), consume, one line per level until the consumer dies
// or the watchdog fires.
//
//   dotnet run                      escalate g(1), g(2), ...
//   dotnet run -- --emit ../input   rewrite the committed payloads
//
// System.Formats.Asn1's analysis found 0 composites: AsnReader is a lazy pull-reader — ReadSequence
// returns a sub-reader for the contents and does NOT recursively descend the nested structure on its
// own, so there is no library-internal traversal to trigger (the same shape as Go's encoding/asn1).
// This PoV drives the reader the way a consumer that walks the whole tree would — recursively calling
// ReadSequence — to show the behaviour on the nested-SEQUENCE payload family. Provenance: ported from
// the mvn BouncyCastle nested-sequence instance (the payload is identical DER).
using System.Formats.Asn1;
using Ttt.PovRunner;

// DER: SEQUENCE (0x30) with definite length, nested n deep around a NULL (0x05 0x00).
static byte[] Generate(int level)
{
    var n = Math.Max(1, level);
    // innermost content is NULL: 05 00
    byte[] cur = new byte[] { 0x05, 0x00 };
    for (var i = 0; i < n; i++)
    {
        // wrap cur in a SEQUENCE. Content length is cur.Length; use definite short/long form.
        var len = cur.Length;
        byte[] lenBytes;
        if (len < 0x80) lenBytes = new byte[] { (byte)len };
        else
        {
            var tmp = new System.Collections.Generic.List<byte>();
            var v = len;
            while (v > 0) { tmp.Insert(0, (byte)(v & 0xff)); v >>= 8; }
            lenBytes = new byte[tmp.Count + 1];
            lenBytes[0] = (byte)(0x80 | tmp.Count);
            for (var k = 0; k < tmp.Count; k++) lenBytes[k + 1] = tmp[k];
        }
        var wrapped = new byte[1 + lenBytes.Length + cur.Length];
        wrapped[0] = 0x30;
        System.Array.Copy(lenBytes, 0, wrapped, 1, lenBytes.Length);
        System.Array.Copy(cur, 0, wrapped, 1 + lenBytes.Length, cur.Length);
        cur = wrapped;
    }
    return cur;
}

static void Walk(AsnReader reader)
{
    while (reader.HasData)
    {
        var tag = reader.PeekTag();
        if (tag.TagValue == (int)UniversalTagNumber.Sequence && tag.IsConstructed)
            Walk(reader.ReadSequence());   // descend into the nested SEQUENCE
        else
            reader.ReadEncodedValue();     // leaf: consume and move on
    }
}

static void Consume(byte[] data)
{
    var reader = new AsnReader(data, AsnEncodingRules.DER);
    Walk(reader);
}

return BoundedRunner.Run(args, Generate, Consume, "nested-sequence-{0}.der");
