# SixLabors.Fonts — 01-composite-glyph-dag

- **pov**: `TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov`
- **timestamp**: 2026-12-08T13:45:52+1300
- **result**: build-fail
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
  Determining projects to restore...
  Restored /Users/jens/Development/TTT2.0/experiments/TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov/pov.csproj (in 82 ms).
  1 of 2 projects are up-to-date for restore.
  Ttt.PovRunner -> /Users/jens/Development/TTT2.0/nuget/Ttt.PovRunner/bin/Release/net10.0/Ttt.PovRunner.dll
/Users/jens/.nuget/packages/sixlabors.fonts/3.2.1/build/SixLabors.Fonts.targets(35,5): error : No Six Labors license found. Set $(SixLaborsLicenseKey), set $(SixLaborsLicenseFile), or add a 'sixlabors.lic' file to the project/workspace. [/Users/jens/Development/TTT2.0/experiments/TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov/pov.csproj]
/Users/jens/.nuget/packages/sixlabors.fonts/3.2.1/build/SixLabors.Fonts.targets(35,5): error : Please obtain a license from https://sixlabors.com/pricing/ [/Users/jens/Development/TTT2.0/experiments/TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov/pov.csproj]

Build FAILED.

/Users/jens/.nuget/packages/sixlabors.fonts/3.2.1/build/SixLabors.Fonts.targets(35,5): error : No Six Labors license found. Set $(SixLaborsLicenseKey), set $(SixLaborsLicenseFile), or add a 'sixlabors.lic' file to the project/workspace. [/Users/jens/Development/TTT2.0/experiments/TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov/pov.csproj]
/Users/jens/.nuget/packages/sixlabors.fonts/3.2.1/build/SixLabors.Fonts.targets(35,5): error : Please obtain a license from https://sixlabors.com/pricing/ [/Users/jens/Development/TTT2.0/experiments/TTF/nuget/SixLabors.Fonts/instances/01-composite-glyph-dag/pov/pov.csproj]
    0 Warning(s)
    1 Error(s)

Time Elapsed 00:00:00.50
```
