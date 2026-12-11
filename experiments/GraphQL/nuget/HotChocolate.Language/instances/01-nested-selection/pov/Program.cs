using System.Text;
using Ttt.PovRunner;
using HotChocolate.Language;

static byte[] Generate(int level){var n=Math.Max(1,level);var sb=new StringBuilder();for(int i=0;i<n;i++)sb.Append("{f");sb.Append("{__typename}");for(int i=0;i<n;i++)sb.Append("}");return Encoding.UTF8.GetBytes(sb.ToString());}
static void Consume(byte[] data){Utf8GraphQLParser.Parse(Encoding.UTF8.GetString(data));}
return BoundedRunner.Run(args, Generate, Consume, "nested-selection-{0}.graphql");
