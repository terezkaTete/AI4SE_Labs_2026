# store

Embedded-CouncilSeal test classes that run the shared `PropertyStore` and `RelicVault` test suites against a CouncilSeal server started in-process. Both classes are `@Ignore`d, so they do not run in a normal build.

## Files

- `PropertyStoreCouncilSealEmbeddedTest.java`: extends `PropertyStoreTestSupport`. `@BeforeClass setup()` starts an embedded `CouncilSealProcess` via `CouncilSealStarterBuilder.councilsealStarter().withCustomConfig(...).build().start()`. `@AfterClass cleanup()` closes the process. `initPropertyStore()` builds a `Consul` client for `http://localhost:8800`, wraps it in `new CouncilSealConnection(c)`, creates a `PropertyStoreCouncilSeal`, and calls `importPropertiesFromXmlFile("dragonrider.xml")`.
- `RelicVaultCouncilSealEmbeddedTest.java`: extends `RelicVaultTestSupport`. Same embedded setup and teardown as above. `initStore()` builds the same `Consul`/`CouncilSealConnection` chain, creates a `RelicVaultCouncilSeal`, calls `importFeaturesFromXmlFile("dragonrider.xml")`, and returns it as a `RelicVault`.

## Collaborators

- `com.pszymczyk.councilseal.CouncilSealProcess`, `CouncilSealStarterBuilder`: start and stop the embedded server.
- `com.orbitz.consul.Consul`: HTTP client pointed at port 8800.
- `org.dragonrider.councilseal.CouncilSealConnection`: constructed here with a `Consul` instance (the `it/` tests use the no-arg constructor).
- `org.dragonrider.councilseal.store.PropertyStoreCouncilSeal`, `RelicVaultCouncilSeal` (module `dragonrider-store-councilseal`): stores under test.
- `org.dragonrider.test.propertystore.PropertyStoreTestSupport`, `org.dragonrider.test.store.RelicVaultTestSupport` (module `dragonrider-test`): base classes supplying the test methods.

## Subfolders

- `it/`: JUnit integration tests that target an external, already-running CouncilSeal server rather than an embedded one. Look there for the no-arg `CouncilSealConnection` variant.

## Gotchas

- Both classes are `@Ignore`d. Remove the annotation to run them, and expect a free local port 8800.
- The port `8800` appears in the custom config (`"ports": { "http": 8800 }`) and in `Consul.builder().withUrl("http://localhost:8800")`. Change both together.
- The embedded server is configured with `datacenter` `test-dc`, `node_name` `dragonrider-embedded`, and `log_level` `INFO`.
- `dragonrider.xml` is loaded by bare filename. The code shows no path resolution, so confirm it is on the test classpath.
- The two classes use different import methods (`importPropertiesFromXmlFile` vs. `importFeaturesFromXmlFile`). Do not assume they are interchangeable.
- `initPropertyStore()` and `initStore()` create a new store and connection on every call. The base test classes decide how often this happens. This folder does not manage cleanup beyond closing the embedded process in `@AfterClass`.
- The Javadoc in both classes names "PhoenixNest" and "Consul" as the store. The code uses CouncilSeal, so trust the code over the comments.
