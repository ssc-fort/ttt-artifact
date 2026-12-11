# kryo — 02-nested-map

- **pov**: `Kryo/mvn/kryo/instances/02-nested-map/pov`
- **timestamp**: 2026-08-12T23:00:40+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.kryo.Main`)

## trace

```
input at level 2 is 6,025 bytes, generated in 939ms and consumed in 536ms
input at level 3 started
input at level 3 is 9,025 bytes, generated in 1,221ms and consumed in 573ms
input at level 4 started
input at level 4 is 12,025 bytes, generated in 1,506ms and consumed in 721ms
input at level 5 started
input at level 5 is 15,025 bytes, generated in 1,334ms and consumed in 713ms
input at level 6 started
input at level 6 is 18,025 bytes, generated in 1,742ms and consumed in 924ms
input at level 7 started
input at level 7 is 21,025 bytes, generated in 1,715ms and consumed in 959ms
input at level 8 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at com.esotericsoftware.kryo.util.DefaultClassResolver.readName(DefaultClassResolver.java:167)
	at com.esotericsoftware.kryo.util.DefaultClassResolver.readClass(DefaultClassResolver.java:151)
	at com.esotericsoftware.kryo.Kryo.readClass(Kryo.java:758)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:869)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	at com.esotericsoftware.kryo.Kryo.readClassAndObject(Kryo.java:877)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:235)
	at com.esotericsoftware.kryo.serializers.MapSerializer.read(MapSerializer.java:42)
	... (stack frames truncated)
```
