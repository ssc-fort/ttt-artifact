# Svg — 01-nested-group

- **pov**: `SVG/nuget/Svg/instances/01-nested-group/pov`
- **timestamp**: 2026-12-08T13:40:41+1300
- **result**: other error (SvgGdiPlusCannotBeLoadedException)
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 148355 started
input at level 148356 started
input at level 148357 started
input at level 148358 started
input at level 148359 started
input at level 148360 started
input at level 148361 started
input at level 148362 started
input at level 148363 started
input at level 148364 started
input at level 148365 started
input at level 148366 started
...
input at level 148342 started
input at level 148343 started
input at level 148344 started
input at level 148345 started
input at level 148346 started
input at level 148347 started
input at level 148348 started
input at level 148349 started
input at level 148350 started
input at level 148351 started
input at level 148352 started
input at level 148353 started
input at level 148354 started
input at level 148355 started
input at level 148356 started
input at level 148357 started
input at level 148358 started
input at level 148359 started
input at level 148360 started
input at level 148361 started
input at level 148362 started
input at level 148363 started
input at level 148364 started
still running (60s elapsed; limit 65s)
input at level 148365 started
timeout reached
reached level 148365
input at level 148366 started
consumer rejected generated inputs; first at level 1: SvgGdiPlusCannotBeLoadedException
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Svg.SvgGdiPlusCannotBeLoadedException: Cannot initialize gdi+ libraries. This is likely to be caused by running on a non-Windows OS without proper gdi+ replacement. Please refer to the documentation for more details.
   at Svg.SvgDocument.EnsureSystemIsGdiPlusCapable()
   at Svg.SvgDocument.Create[T](XmlReader reader, SvgElementFactory elementFactory, List`1 styles)
   at Svg.SvgDocument.Create[T](XmlReader reader, String css)
   at Svg.SvgDocument.FromSvg[T](String svg)
   at Program.<<Main>$>g__Consume|0_1(Byte[] data) in /Users/jens/Development/TTT2.0/experiments/SVG/nuget/Svg/instances/01-nested-group/pov/Program.cs:line 6
   at Ttt.PovRunner.BoundedRunner.Escalate(Func`2 generate, Action`1 consume, RunState state) in /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/BoundedRunner.cs:line 169
--- other exception stacktrace ends here --- 
other error: SvgGdiPlusCannotBeLoadedException (first seen at level 1, consumption)
--- other exception stacktrace started here --- 
at input level 1 (consumption)
Svg.SvgGdiPlusCannotBeLoadedException: Cannot initialize gdi+ libraries. This is likely to be caused by running on a non-Windows OS without proper gdi+ replacement. Please refer to the documentation for more details.
   at Svg.SvgDocument.EnsureSystemIsGdiPlusCapable()
   at Svg.SvgDocument.Create[T](XmlReader reader, SvgElementFactory elementFactory, List`1 styles)
   at Svg.SvgDocument.Create[T](XmlReader reader, String css)
   at Svg.SvgDocument.FromSvg[T](String svg)
   at Program.<<Main>$>g__Consume|0_1(Byte[] data) in /Users/jens/Development/TTT2.0/experiments/SVG/nuget/Svg/instances/01-nested-group/pov/Program.cs:line 6
   at Ttt.PovRunner.BoundedRunner.Escalate(Func`2 generate, Action`1 consume, RunState state) in /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/BoundedRunner.cs:line 169
--- other exception stacktrace ends here --- 
other error: SvgGdiPlusCannotBeLoadedException (first seen at level 1, consumption)
```
