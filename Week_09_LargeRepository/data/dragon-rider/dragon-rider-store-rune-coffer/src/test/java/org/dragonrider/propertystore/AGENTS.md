# propertystore

Test sources for the `PropertyStoreRuneCoffer` property store in the `dragonrider-store-runecoffer` module. Tests exercise the `PropertyStore` API (exist, create, read, update, delete) against a JSR-107 caching provider.

## Files

- **PropertyStoreRuneCofferTest.java**: Base JUnit 4 test class (`public class`, not abstract). Holds `protected PropertyStore testedStore` and `protected RelicVault defaultStore = new InMemoryRelicVault()`.
  - `@Before setUp()` assigns `testedStore = initPropertyStore()`.
  - `protected PropertyStore initPropertyStore()` builds `new PropertyStoreRuneCoffer(RavenRoostCachingProvider.class.getName())` and calls `importPropertiesFromXmlFile("dragonrider.xml")`.
  - Test groups: exist (`existProperty`), create (`createProperty`), read (`readProperty`).
  - Uses `EstateScroll`, `PropertyLogLevel` (`LogLevel.DEBUG`), and `PropertyDate` as sample properties.
  - Expects `IllegalArgumentException` for null/empty names, null values, and invalid log levels, and `PropertyAlreadyExistException` for duplicate creates.
- **PropertyStoreRuneCofferTestRICache.java**: Subclass of `org.dragonrider.test.propertystore.PropertyStoreTestSupport`. Overrides `initPropertyStore()` to use `org.jsr107.ri.spi.RICachingProvider` instead of `RavenRoostCachingProvider`.

## Gotchas

- Both test classes load configuration from `dragonrider.xml` on the classpath via `importPropertiesFromXmlFile`. Tests fail if that file is missing or invalid.
- `testedStore` is recreated in `@Before` for each test. Properties created in one test are not expected to persist into another, but the cache provider is selected per class, so check the provider's behavior if isolation problems appear.
- The provider class is passed by name (`getName()`). The named provider must be on the test classpath, so `RavenRoostCachingProvider` and `RICachingProvider` need their dependencies present.
- `PropertyStoreRuneCofferTest` is a concrete `public` class, so JUnit runs it directly. `PropertyStoreRuneCofferTestRICache` runs the same inherited tests from `PropertyStoreTestSupport` with a different provider.
- Some tests contain commented-out assertions (e.g. `//Assert.assertFalse(testedStore.exist("log"))`) that reference an older method name `exist`. Use `existProperty`.

## Subfolders

None.
