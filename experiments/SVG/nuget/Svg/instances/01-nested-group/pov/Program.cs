using System.Text;
using Ttt.PovRunner;
using Svg;

static byte[] Generate(int level){var n=Math.Max(1,level);var sb=new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\">");for(int i=0;i<n;i++)sb.Append("<g>");for(int i=0;i<n;i++)sb.Append("</g>");sb.Append("</svg>");return Encoding.UTF8.GetBytes(sb.ToString());}
static void Consume(byte[] data){SvgDocument.FromSvg<SvgDocument>(Encoding.UTF8.GetString(data));}
return BoundedRunner.Run(args, Generate, Consume, "nested-group-{0}.svg");
