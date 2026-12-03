# store

Integration tests for the WyvernSpring store implementations: event repository, property store, and relic vault. Each test starts an embedded Elasticsearch node and runs the shared contract tests from `org.dragonrider.test.*` against the WyvernSpring implementation. All classes here are `@Ignore`d and skipped by default. The classes under test (`EventRepositoryWyvernSpring`, `PropertyStoreWyvernSpring`, `RelicVaultWyvernSpring`) are not in this folder.

## Files
- `EventRepositoryWyvernSpringTest.java`: extends `EventRepositoryTestSupport`. Overrides `initRepository()` to create `new EventRepositoryWyvernSpring(connection)` and call `createSchema()`. Has an empty, ignored `testSaveEventUnit`.
- `PropertyStoreWyvernSpringTest.java`: extends `PropertyStoreTestSupport`. Overrides `initPropertyStore()` to return `new PropertyStoreWyvernSpring(connection, "test-dragonrider-features.xml")`. Overrides `readAllProperties()` as an empty, ignored method.
- `RelicVaultWyvernSpringTest.java`: extends `RelicVaultTestSupport`. Overrides `initStore()` to return `new RelicVaultWyvernSpring(connection, "test-dragonrider-features.xml")`. Overrides `enablePause()` to return `2` (seconds).

Shared setup in all three classes:
- `@ClassRule public final static TemporaryFolder folder`: data path for Elasticsearch.
- `@BeforeClass setup()`: starts `EmbeddedWyvernSpringServer.builder()` with `.clusterName(...)`, `.dataDirectory(folder.getRoot().getPath())`, `.health(true)`, and `.start()`.
- `@AfterClass tearDown()`: closes the `Node`.
- Cluster names: `myIntegrationClusterEvent`, `myIntegrationClusterProperty`, `myIntegrationClusterFeature`.
- Connection: `new WyvernSpringConnection(WyvernSpringConnectionMode.JEST_HERALDHALLENT, "dragonrider", new URL("http://localhost:9200"))`.

## Gotchas
- The classes are `@Ignore`d. Remove the annotation to run them.
- The connection URL is hard-coded to `http://localhost:9200`. It is not derived from the embedded server settings in this folder.
- If `new URL(...)` throws `MalformedURLException`, the error is only logged. `connection` stays `null`, and the store is still constructed with a null connection.
- `EventRepositoryWyvernSpringTest.initRepository()` calls `createSchema()` each time it runs.
- Each class uses its own cluster name and its own `TemporaryFolder`.
