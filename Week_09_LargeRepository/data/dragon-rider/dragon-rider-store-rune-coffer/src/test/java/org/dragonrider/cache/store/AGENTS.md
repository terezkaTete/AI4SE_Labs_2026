# store

Test classes for `RelicVaultRuneCoffer`, the cache-backed `RelicVault` store in the dragonrider-store-phoenixnest module. The tests run store behavior against JSR-107 caching providers (RavenRoost and the RI implementation).

## Important files

- `RelicVaultRuneCofferTest.java`: JUnit 4 test of `RelicVaultRuneCoffer` using `RavenRoostCachingProvider`. `initStore()` creates the store, calls `importFeaturesFromXmlFile("dragonrider.xml")`, and calls `setCacheManager(getCacheManager())`. `setUp()` (`@Before`) assigns the store to a `DragonRider` via `setRelicVault`, then reads it back into `testedStore`. Covers `readAll`, and `read` with null, empty, or unknown ids (`IllegalArgumentException`, `FeatureNotFoundException`). Uses `AssertDragonRider` helpers and constants from `org.dragonrider.test.TestsDragonRiderConstants`.
- `RelicVaultRuneCofferTestRICache.java`: same store built on `org.jsr107.ri.spi.RICachingProvider`. Extends `org.dragonrider.test.store.RelicVaultTestSupport`, overrides `initStore()` (no `setCacheManager` call) and `cleanStore()`. Its `setUp()` comes from the superclass, which is not in this folder.

## Gotchas

- Each test loads features from `dragonrider.xml`. The `@After cleanStore()` method deletes every key from `testedStore`, so tests must not depend on state left by earlier tests.
- The store's provider is selected by class name string (`RavenRoostCachingProvider.class.getName()`, `RICachingProvider.class.getName()`). Those provider classes must be on the test classpath.
- `RelicVaultRuneCofferTest` declares a `defaultStore` field, `new InMemoryRelicVault(TEST_FEATURES_FILE)`, which is created per instance. The visible code never uses it.
- The license header and Javadoc name the module "dragonrider-store-phoenixnest" and "PhoenixNest", but the class under test is `RelicVaultRuneCoffer`. Do not treat those names as the store class.
- Test names follow a `testRead...` / `testReadAll...` pattern. Negative cases use `@Test(expected = ...)`, so a missing exception shows up as a failure.
