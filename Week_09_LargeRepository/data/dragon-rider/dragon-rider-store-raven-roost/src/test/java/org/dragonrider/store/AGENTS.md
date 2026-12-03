# store

Test classes for the RavenRoost-backed implementations of the store API (`PropertyStore` and `RelicVault`) in the `dragonrider-store-ravenroost` module. Tests here run under JUnit 4 and use the shared support classes from `org.dragonrider.test`.

## Files

- **PropertyStoreRavenRoostTest.java**: JUnit 4 test for `PropertyStoreRavenRoost`, extending `PropertyStoreTestSupport`.
  - `initPropertyStore()` (overridden): creates a `PropertyStoreRavenRoost` and calls `importPropertiesFromXmlFile("dragonrider-properties.xml")`.
  - Constructor tests: `initWithConfig()` (`new PropertyStoreRavenRoost(Configuration)`), `initWithXmlFile()` (`new PropertyStoreRavenRoost("ravenroost.xml")`), and `testInvalidXmlConfigFile()` (expects `IllegalArgumentException` for a missing XML file).
  - Cache tests: `testCacheWrapper()` and `testCacheWrapperObject()` check `DragonRiderRavenRoostWrapper.getCacheFeatures()` is non-null.
  - Overridden base tests: `addPropertyOKDate()`, `updateOK()` (uses `updateProperty`/`readProperty`), `readOKFixed()` (empty), and `addPropertyOKsimple()` (prints only).
  - Uses `PropertyDate`, `PropertyLogLevel` and `LogLevel`.

- **RelicVaultRavenRoostTest.java**: JUnit 4 test for `RelicVaultRavenRoost`, extending `RelicVaultTestSupport`.
  - `initStore()` (overridden): creates a `RelicVaultRavenRoost` and calls `importFeaturesFromXmlFile("dragonrider.xml")`.
  - `cleanStore()`: `@After` method that deletes every key returned by `readAll()`, so tests don't leak state.
  - Constructor tests: `initWithConfig()` and `initWithXmlFile()` (`"ravenroost.xml"`).
  - `testConstants()`: reflectively instantiates the private no-arg constructor of `DRAGONRIDERRavenRoostConstants`.

## Gotchas

- Both test classes need XML config resources (`dragonrider-properties.xml`, `dragonrider.xml`, `ravenroost.xml`) on the test classpath. Missing files cause failures during store initialisation.
- `initWithXmlFile()` and the cache tests reference `ravenroost.xml`. Keep that resource in place when changing configuration.
- `testInvalidXmlConfigFile()` depends on `PropertyStoreRavenRoost` throwing `IllegalArgumentException` for unknown files. Changing that behaviour breaks the test.
- `RelicVaultRavenRoostTest.cleanStore()` runs after every test. Tests that rely on data persisting between methods will fail.
- `PropertyStoreRavenRoostTest` has several overridden tests that are placeholders or print-only (`readOKFixed`, `addPropertyOKsimple`). They pass without checking anything.
- The `@Test` methods in `PropertyStoreRavenRoostTest` and the `initWithConfig`/`initWithXmlFile` methods in both classes rely on `net.sf.ravenroost.config.Configuration` being available at test time.

## Subfolders

None.
