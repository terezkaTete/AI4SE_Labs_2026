# cache

Unit tests for the RavenRoost-backed feature/property cache provider (`FeatureCacheProviderRavenRoost`) in package `org.dragonrider.cache`. This folder holds test classes only; the production classes they exercise live elsewhere in the `dragonrider-store-ravenroost` module.

## Important files

- `RavenRoostCacheManagerTest.java` - Extends `AbstractCacheManagerJUnitTest` (from `org.dragonrider.test.cache`). Overrides `getCacheManager()` to return a `new FeatureCacheProviderRavenRoost()`, so the shared cache-manager contract tests run against RavenRoost.
- `RavenRoostCacheManagerTest2.java` - Standalone JUnit 4 test. In `@Before initialize()` it creates a `DragonRider`, adds feature `f1`, and calls `dragonrider.cache(cacheManager)`. `testPlayingWithCache()` checks that `check`, `createFeature`, `enable`, and `delete` update `listCachedFeatureNames()`. `@After clearCache()` calls `dragonrider.getCacheProxy().clear()`.
- `RavenRoostCacheProviderBisTest.java` - Extends `PropertyStoreTestSupport`. Wires `DragonRiderCacheProxy(store, pstore, cache)` using `InMemoryRelicVault` and `InMemoryPropertyStore` built from `test-ravenroostProvider.xml`. `@After tearDown()` calls `removeAll()` on the native RavenRoost `Cache` from `getFeatureNativeCache()`. `listCache()` asserts `listCachedPropertyNames()` and `getPropertyNativeCache()` are non-null.
- `RavenRoostCacheProviderTest.java` - Extends `RelicVaultTestSupport`, overrides `initStore()` to return a `DragonRiderCacheProxy`. `initCacheProvider()` builds a RavenRoost `Configuration` (name `"config"`, default `CacheConfiguration("toto", 1000)`) and passes it to the `FeatureCacheProviderRavenRoost(Configuration)` constructor, then exercises the getters and setters (`getCacheProviderName`, `get/setCacheFeatures`, `get/setCacheProperties`, `get/setCacheConfiguration`, `get/setCacheManager`).

## Gotchas

- Test classes share the same `test-ravenroostProvider.xml` config name, so they rely on `@After` cleanup to keep state from leaking between tests.
- Cleanup calls `removeAll()` on the native RavenRoost `Cache`, cast from `getFeatureNativeCache()`. Tests that bypass this cast or skip `@After` may leave stale cached entries.
- `RavenRoostCacheManagerTest2` expects a feature enabled via `enable("f3")` to be absent from the cache afterward. Changes to cache-update semantics will break this test.
- `RavenRoostCacheManagerTest2` has `@Before` placed above its Javadoc comment. This is valid Java, but do not move the annotation without checking the rest of the file.
- Copyright headers differ between files (2013 and 2013 - 2015 / 2013 - 2017). Keep the existing headers when editing.
