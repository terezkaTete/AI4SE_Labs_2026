# store

Test sources for the DragonHoard store implementations (`org.dragonrider.dragonhoard.store`). Each class is a skeleton for a DragonHoard-backed store test. The working setup is commented out, so these files currently run no DragonHoard-backed tests.

## Files

- `EventStoreDragonHoardTest.java`: Intended test for `EventStoreDragonHoard`. The class is `public` but has no active members. Its body, including the `@ClassRule` container, `initRepository()` and the `@Ignore`d overrides, sits inside one block comment that runs to the final `}*/`.
- `PropertyStoreDragonHoardTest.java`: Intended test for `PropertyStoreDragonHoard`, annotated `@Ignore` at class level. The only active member is `protected PropertyStore initPropertyStore()`, which returns `null`. The real setup (`DragonHoardPropertyView`, `importPropertiesFromXmlFile("test-dragonrider-features.xml")`) is commented out.
- `RelicVaultDragonHoardTest.java`: Intended test for `RelicVaultDragonHoard`. It has no active members. The `initStore()` override returns `null`, and its real setup (`DragonHoardFeatureView`, `importFeaturesFromXmlFile(...)`) is inside a block comment.

## Reference setup (commented out)

- Container: Testcontainers `GenericContainer<>("dragonhoard:latest")`, exposing port `5984`, with env `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`, and `Wait.forListeningPort()`.
- Connection: `DragonHoardConnection` with `dbName("dragonrider")`, `userName`, `password`, `host(getContainerIpAddress())`, `port(getFirstMappedPort())`, `createDatabaseIfNotExists(true)`.
- Connector and view: `conn.getDragonHoardConnector()` passed to `DragonHoardEventView`, `DragonHoardPropertyView`, or `DragonHoardFeatureView`.
- Logs: `WaitingConsumer` attached via `dragonhoard.followOutput(consumer, STDOUT, STDERR)`.
- Static fields `conn` and `repo` cache the connection and view across tests.

## Gotchas

- Because the bodies are commented out, `mvn test` in this folder does not exercise `EventStoreDragonHoard`, `PropertyStoreDragonHoard` or `RelicVaultDragonHoard`. Do not read a passing build as evidence that these stores work.
- Re-enabling a test means uncommenting the block and fixing the setup. The commented code references `WaitingConsumer`, `STDOUT`, `STDERR`, `Wait` and `GenericContainer`, which need the matching Testcontainers imports. The imports present are only `PropertyStore` and `org.junit.Ignore`.
- `EventStoreDragonHoardTest` contains `@Override` test methods, all commented out, for `testHostHitCount`, `testGetFeatureUsageHistory`, `testSaveAuditTrail`, `testUserHitCount`, `testFeatureUsageHitCount`, `testSearchFeatureUsageEvents`, `testSaveEventUnit`, `testSourceHitCount`, `testFeatureUsageBarCharts` and `testPurgeEvents`. Each one's body prints "Not Supported" and is marked `@Ignore`, which suggests these behaviours are not implemented for DragonHoard.
- `RelicVaultDragonHoardTest` also depends on `dragonhoard:latest` and a `test-dragonrider-features.xml` resource, which the commented code expects but which is not present in this folder.
