# BouncyCastle.Cryptography — 01-nested-sequence

- **pov**: `ASN1/nuget/BouncyCastle.Cryptography/instances/01-nested-sequence/pov`
- **timestamp**: 2026-12-08T13:15:30+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 33062 started
input at level 33063 started
input at level 33064 started
input at level 33065 started
input at level 33066 started
input at level 33067 started
input at level 33068 started
input at level 33069 started
input at level 33070 started
input at level 33071 started
input at level 33072 started
input at level 33073 started
...
timeout reached
reached level 33072
consumer rejected generated inputs; first at level 65: Asn1Exception
--- other exception stacktrace started here --- 
at input level 65 (consumption)
Org.BouncyCastle.Asn1.Asn1Exception: maximum nested construction level reached
   at Org.BouncyCastle.Asn1.Asn1InputStream.DecrementDepth(Int32 parentDepth)
   at Org.BouncyCastle.Asn1.Asn1InputStream.CreateSubStream(Stream sub, Int32 limit)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector()
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadVector(DefiniteLengthInputStream defIn)
   at Org.BouncyCastle.Asn1.Asn1InputStream.BuildObject(Int32 tagHdr, Int32 tagNo, Int32 length)
   at Org.BouncyCastle.Asn1.Asn1InputStream.ReadObject()
--- other exception stacktrace ends here --- 
note: Asn1Exception first seen at level 65 (consumption); earlier level(s) consumed cleanly
```
