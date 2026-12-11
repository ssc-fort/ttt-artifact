using System.Text;
using Ttt.PovRunner;
using Tomlet;

static byte[] Generate(int level){var n=Math.Max(1,level);return Encoding.UTF8.GetBytes("a = "+new string('[',n)+"1"+new string(']',n));}
static void Consume(byte[] data){new TomlParser().Parse(Encoding.UTF8.GetString(data));}
return BoundedRunner.Run(args, Generate, Consume, "nested-array-{0}.toml");
