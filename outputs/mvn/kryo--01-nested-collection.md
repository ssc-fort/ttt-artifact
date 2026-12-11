# kryo — 01-nested-collection

- **pov**: `Kryo/mvn/kryo/instances/01-nested-collection/pov`
- **timestamp**: 2026-08-12T23:00:38+1200
- **result**: stackoverflow
- **runner**: java (`io.github.ssc_fort.pov.kryo.Main`)

## trace

```
input at level 2 is 5,025 bytes, generated in 851ms and consumed in 459ms
input at level 3 started
input at level 3 is 7,525 bytes, generated in 925ms and consumed in 442ms
input at level 4 started
input at level 4 is 10,025 bytes, generated in 1,023ms and consumed in 496ms
input at level 5 started
input at level 5 is 12,525 bytes, generated in 1,277ms and consumed in 661ms
input at level 6 started
input at level 6 is 15,025 bytes, generated in 1,144ms and consumed in 653ms
input at level 7 started
input at level 7 is 17,525 bytes, generated in 1,231ms and consumed in 696ms
input at level 8 started
...
terminal exception: java.lang.StackOverflowError
java.lang.StackOverflowError
	at com.esotericsoftware.kryo.util.DefaultClassResolver.readName(DefaultClassResolver.java:167)
	at com.esotericsoftware.kryo.util.DefaultClassResolver.readClass(DefaultClassResolver.java:151)
	at com.esotericsoftware.kryo.Kryo.readClass(Kryo.java:758)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:222)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:241)
	at com.esotericsoftware.kryo.serializers.CollectionSerializer.read(CollectionSerializer.java:44)
	at com.esotericsoftware.kryo.Kryo.readObject(Kryo.java:796)
	... (stack frames truncated)
```
