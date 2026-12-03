# emberforge

Test folder for the EmberForge-backed `javax.cache` (JCache) `CacheManager` implementation. `CacheManagerEmberForgeTest` runs the shared `AbstractCacheManagerJUnitTest` suite against `DragonRiderCacheManagerEmberForge`, using an embedded EmberForge instance.

## Files

- `CacheManagerEmberForgeTest.java`: JUnit 4 test that extends `org.dragonrider.test.cache.AbstractCacheManagerJUnitTest`.
  - `@BeforeClass public static startEmberForge()`: sets the static `EmberForge emberforge = Ignition.start()`.
  - `protected DRAGONRIDERCacheManager getCacheManager()`: overrides the base-class hook. On first call it sets the inherited `cacheManager` field to `new DragonRiderCacheManagerEmberForge(emberforge)` and returns it.
  - `@AfterClass public static stopEmberForge()`: calls `emberforge.close()` if the instance is non-null.

## Dependencies

- `org.apache.emberforge`: `EmberForge`, `Ignition`.
- `org.dragonrider.cache`: `DRAGONRIDERCacheManager`.
- `org.dragonrider.test.cache`: `AbstractCacheManagerJUnitTest` (provides the `cacheManager` field and the test methods; not in this folder).
- `DragonRiderCacheManagerEmberForge` is used without an import, so it is expected in the same package. Its source is not in this folder.
- JUnit 4 (`@BeforeClass`, `@AfterClass`).

## Gotchas

- The cache manager is created lazily in `getCacheManager()`, not in a field initializer or constructor. Create it there if you add setup.
- `emberforge` is static and shared by all tests in the class. It starts once before the class and closes once after it. A failure in `Ignition.start()` fails the whole class before any test runs.
- The class Javadoc says "Test are skipped as a grid is required." The code has no `@Ignore` and starts EmberForge in `@BeforeClass`, so the tests do run. Do not rely on the Javadoc to skip them.
- The Javadoc also says "Implementation of CacheManager for feautres and StormForge", which is a copy-paste leftover. The class is a test for EmberForge.
- The license header names `dragonrider-store-runecoffer`, but the test targets EmberForge. Check the module before moving the file.
- Sibling test folder `store/` holds the same lifecycle pattern for the property and relic-vault stores. Each class has its own `EmberForge` instance.

## Subfolders

- `store/`: EmberForge-backed tests for `PropertyStoreEmberForge` and `RelicVaultEmberForge`. Look there for store-level tests.
