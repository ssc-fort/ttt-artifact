# PDFsharp — 01-nested-array

- **pov**: `PDF/nuget/PDFsharp/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:37:30+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 9442 is 19219 bytes, generated in 0ms and consumed in 0ms
input at level 9443 started
input at level 9443 is 19221 bytes, generated in 0ms and consumed in 3ms
input at level 9444 started
input at level 9444 is 19223 bytes, generated in 0ms and consumed in 0ms
input at level 9445 started
input at level 9445 is 19225 bytes, generated in 0ms and consumed in 5ms
input at level 9446 started
input at level 9446 is 19227 bytes, generated in 0ms and consumed in 0ms
input at level 9447 started
input at level 9447 is 19229 bytes, generated in 0ms and consumed in 0ms
input at level 9448 started
...
Stack overflow.
Repeated 9445 times:
--------------------------------
   at PdfSharp.Pdf.IO.Parser.ParseObject(PdfSharp.Pdf.IO.Symbol)
```
