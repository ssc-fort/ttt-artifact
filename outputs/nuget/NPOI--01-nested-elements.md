# NPOI — 01-nested-elements

- **pov**: `OOXML/nuget/NPOI/instances/01-nested-elements/pov`
- **timestamp**: 2026-12-08T13:36:27+1300
- **result**: stackoverflow
- **runner**: dotnet (heap cap 8192 MB)

## trace

```
input at level 501 is 1146 bytes, generated in 0ms and consumed in 1ms
input at level 502 started
input at level 502 is 1147 bytes, generated in 0ms and consumed in 1ms
input at level 503 started
input at level 503 is 1147 bytes, generated in 0ms and consumed in 1ms
input at level 504 started
input at level 504 is 1147 bytes, generated in 0ms and consumed in 1ms
input at level 505 started
input at level 505 is 1147 bytes, generated in 0ms and consumed in 1ms
input at level 506 started
input at level 506 is 1146 bytes, generated in 0ms and consumed in 1ms
input at level 507 started
...
Stack overflow.
   at NPOI.OpenXmlFormats.Wordprocessing.CT_P.Parse(System.Xml.XmlNode, System.Xml.XmlNamespaceManager)
   at NPOI.OpenXmlFormats.Wordprocessing.CT_SdtContentBlock.Parse(System.Xml.XmlNode, System.Xml.XmlNamespaceManager)
   at NPOI.OpenXmlFormats.Wordprocessing.CT_SdtBlock.Parse(System.Xml.XmlNode, System.Xml.XmlNamespaceManager)
```
