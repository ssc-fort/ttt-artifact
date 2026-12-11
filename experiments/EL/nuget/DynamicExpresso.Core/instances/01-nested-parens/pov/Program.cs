using System.Text;
using Ttt.PovRunner;
using DynamicExpresso;

static byte[] Generate(int level){var n=Math.Max(1,level);return Encoding.UTF8.GetBytes(new string(((char)40),n)+"1"+new string(((char)41),n));}
static void Consume(byte[] data){new Interpreter().Parse(Encoding.UTF8.GetString(data));}
return BoundedRunner.Run(args, Generate, Consume, "nested-parens-{0}.txt");
