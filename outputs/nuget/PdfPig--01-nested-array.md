# PdfPig — 01-nested-array

- **pov**: `PDF/nuget/PdfPig/instances/01-nested-array/pov`
- **timestamp**: 2026-12-08T13:36:29+1300
- **result**: timeout
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 158502 started
input at level 158503 started
input at level 158504 started
input at level 158505 started
input at level 158506 started
input at level 158507 started
input at level 158508 started
input at level 158509 started
input at level 158510 started
input at level 158511 started
input at level 158512 started
input at level 158513 started
...
timeout reached
reached level 158510
consumer rejected generated inputs; first at level 255: PdfDocumentStackDepthException
--- other exception stacktrace started here --- 
at input level 255 (consumption)
UglyToad.PdfPig.Core.PdfDocumentStackDepthException: Exceeded maximum nesting depth of 256.
   at UglyToad.PdfPig.Core.StackDepthGuard.Enter()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
   at UglyToad.PdfPig.Tokenization.ArrayTokenizer.TryTokenize(Byte currentByte, IInputBytes inputBytes, IToken& token)
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNextInternal()
   at UglyToad.PdfPig.Tokenization.Scanner.CoreTokenScanner.MoveNext()
--- other exception stacktrace ends here --- 
note: PdfDocumentStackDepthException first seen at level 255 (consumption); earlier level(s) consumed cleanly
```
