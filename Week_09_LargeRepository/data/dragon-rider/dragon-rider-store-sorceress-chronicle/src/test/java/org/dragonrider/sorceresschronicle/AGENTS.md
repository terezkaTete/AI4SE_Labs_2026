# sorceresschronicle

Unit and integration tests for the SorceressChronicle store implementations of the DragonRider `EventRepository`, `PropertyStore` and `RelicVault`, plus the `SorceressChronicleConnection`, constants, mapper and query builder. Every test class here is annotated `@Ignore` because the embedded SorceressChronicle server is marked "KO" in the source, so these tests do not run as-is.

## Files

- `EventRepositorySorceressChronicleTest.java`: extends `EventRepositoryTestSupport` (from the `org.dragonrider.test.audit` test support). `@BeforeClass` starts the embedded server via `EmbeddedSorceressChronicleServerHelper.startEmbeddedSorceressChronicle(15000)`, then creates `SorceressChronicleConnection("127.0.0.1", 9142)` and calls `createKeySpace()`. `initRepository()` builds `EventRepositorySorceressChronicle(conn)` and calls `createSchema()`. `testCustom()` exercises `getTtl/setTtl`, `getConn/setConn`, `getBuilder/setBuilder`.
- `PropertyStoreSorceressChronicleTest.java`: extends `PropertyStoreTestSupport`. `initPropertyStore()` builds `PropertyStoreSorceressChronicle(conn)`, then calls `createSchema()`, `clear()` and `importPropertiesFromXmlFile("test-dragonrider-features.xml")`. `testCustoms()` checks `setConn/getConn` on the no-arg constructor.
- `RelicVaultSorceressChronicleTest.java`: extends `RelicVaultTestSupport`. `initStore()` builds `RelicVaultSorceressChronicle(conn)`, then calls `createSchema()`, `clear()` and `importFeaturesFromXmlFile("dragonrider.xml")`. `testCustoms()` checks `setConn/getConn`.
- `SorceressChronicleTest.java`: unit tests for the connection and helpers in `org.dragonrider.sorceresschronicle`.
  - Private constructors of `SorceressChronicleConstants` and `SorceressChronicleMapper` are invoked via reflection.
  - `SorceressChronicleQueryBuilder.cqlUserHitCount(EventQueryDefinition)` and `cqlCreateEvent(int)` are checked for non-null results.
  - `SorceressChronicleConnection` methods covered: `createKeySpace()`, `createKeySpace(String, int)`, `setKeySpace`, `setReplicationFactor`, `dropSchema`, `initSession`, `setUserName`, `setUserPassword`, `setHostName`, `setPort`, `setCluster`, `close`.
  - Expects `NoHostAvailableException` when connecting to `localhost` without a server.
  - The file ends with a commented-out `DragonRider` setup block and the source is truncated after it.

## Gotchas

- All four classes carry `@Ignore`. Remove it only after the embedded server issue is fixed.
- The `@BeforeClass` methods require the embedded server on `127.0.0.1:9142` and a 15000 ms startup wait. The shared `conn` is a static field reused across tests.
- `PropertyStoreSorceressChronicleTest` and `RelicVaultSorceressChronicleTest` load XML fixtures (`test-dragonrider-features.xml`, `dragonrider.xml`) from the classpath, so these resources must exist in test resources.
- `testCustoms`/`testCustom` methods use no-arg constructors and setters; they do not exercise real storage.
- The file header is the Apache 2.0 license block (Copyright 2013 - 2016 DRAGONRIDER).
