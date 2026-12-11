# System.Formats.Asn1 — 01-nested-sequence

- **pov**: `ASN1/nuget/System.Formats.Asn1/instances/01-nested-sequence/pov`
- **timestamp**: 2026-12-08T13:16:31+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 11024 is 43929 bytes, generated in 8ms and consumed in 0ms
input at level 11025 started
input at level 11025 is 43933 bytes, generated in 8ms and consumed in 0ms
input at level 11026 started
input at level 11026 is 43937 bytes, generated in 8ms and consumed in 0ms
input at level 11027 started
input at level 11027 is 43941 bytes, generated in 8ms and consumed in 0ms
input at level 11028 started
input at level 11028 is 43945 bytes, generated in 8ms and consumed in 0ms
input at level 11029 started
input at level 11029 is 43949 bytes, generated in 9ms and consumed in 0ms
input at level 11030 started
...
Stack overflow.
Repeated 11028 times:
--------------------------------
   at Program.<<Main>$>g__Walk|0_1(System.Formats.Asn1.AsnReader)
```
