# kryo — 03-object-chain

- **pov**: `Kryo/mvn/kryo/instances/03-object-chain/pov`
- **timestamp**: 2026-08-12T23:00:42+1200
- **result**: other (rc=1)
- **runner**: java (`io.github.ssc_fort.pov.kryo.Main`)

## trace

```
input at level 1 started
input at level 1 is 1,538 bytes, generated in 21,807ms and consumed in 7,097ms
input at level 2 started
input at level 2 is 3,038 bytes, generated in 739ms and consumed in 501ms
input at level 3 started
input at level 3 is 4,538 bytes, generated in 1,043ms and consumed in 503ms
input at level 4 started
input at level 4 is 6,038 bytes, generated in 974ms and consumed in 533ms
input at level 5 started
input at level 5 is 7,538 bytes, generated in 1,089ms and consumed in 591ms
input at level 6 started
...
input at level 1 started
input at level 1 is 1,538 bytes, generated in 21,807ms and consumed in 7,097ms
input at level 2 started
input at level 2 is 3,038 bytes, generated in 739ms and consumed in 501ms
input at level 3 started
input at level 3 is 4,538 bytes, generated in 1,043ms and consumed in 503ms
input at level 4 started
input at level 4 is 6,038 bytes, generated in 974ms and consumed in 533ms
input at level 5 started
input at level 5 is 7,538 bytes, generated in 1,089ms and consumed in 591ms
input at level 6 started
terminal exception: java.lang.NoClassDefFoundError
java.lang.NoClassDefFoundError: Could not initialize class java.lang.StringBuffer
	at com.esotericsoftware.kryo.KryoException.addTrace(KryoException.java:57)
	at com.esotericsoftware.kryo.serializers.ReflectField.read(ReflectField.java:147)
	at com.esotericsoftware.kryo.serializers.FieldSerializer.read(FieldSerializer.java:130)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at io.github.ssc_fort.pov.kryo.Main.consume(Main.java:144)
	at io.github.ssc_fort.pov.kryo.Main.main(Main.java:107)
```
