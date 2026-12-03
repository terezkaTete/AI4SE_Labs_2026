# cache

Tests for `DragonRiderRuneCofferManager`, the cache manager that stores features and properties through a JSR-107 caching provider. Each test class binds the manager to one provider by class name. The test methods are inherited from `AbstractCacheManagerJUnitTest` (package `org.dragonrider.test.cache`, outside this folder).

## Important files

- `FeatureCacheProviderRavenRoostTest.java`: extends `AbstractCacheManagerJUnitTest` and overrides `getCacheManager()` to return `new DragonRiderRuneCofferManager(RavenRoostCachingProvider.class.getName())`. Declares no test methods. Needs `org.ravenroost.jsr107.RavenRoostCachingProvider` on the test classpath.
- `FeatureCacheProviderRuneCofferRITest.java`: same base class and `getCacheManager()` pattern, using `org.jsr107.ri.spi.RICachingProvider`. Adds these JUnit 4 tests:
  - `testCacheManagerProperties`: checks `getCacheProviderName()`, `getNativeCache()`, and `getPropertyNativeCache()`. Then exercises `putProperty(EstateScroll)`, `getProperty`, `listCachedPropertyNames`, and `evictProperty`.
  - `testCacheManagerFeatures`: checks `getFeatureNativeCache()`. Then exercises `putFeature(Feature)`, `getFeature`, `listCachedFeatureNames`, and `evictFeature`. Finishes with `setFeaturesCache(getFeaturesCache())`.
  - `testCacheManagerNotInitialized`, `...Bis`, `...Native`: use `@Test(expected = IllegalArgumentException.class)` on a manager built with `new DragonRiderRuneCofferManager()`. They call `createCacheForFeatures()`, `createCacheForProperties()`, and `getNativeCache()`.

## Subfolders

- `store/`: tests for `RelicVaultRuneCoffer`, the cache-backed `RelicVault` store, run against the RavenRoost and RI providers. Look there for store behavior, not cache manager behavior.

## Gotchas

- The manager receives a provider class name string, not a provider instance. The provider class must be on the test classpath.
- A manager built with the no-arg constructor is not initialized. Cache creation and native cache access throw `IllegalArgumentException` until a provider is supplied.
- `FeatureCacheProviderRavenRoostTest` has no visible `@Test` methods. Its coverage comes entirely from the superclass, which is not in this folder.
- The Javadoc of `FeatureCacheProviderRavenRoostTest` calls the class an "Implementation of CacheManager" and misspells "features". It is a test class.
- License headers name different modules: `dragonrider-store-runecoffer` in the RavenRoost file and `dragonrider-store-ravenroost` in the RI file.
- `testCacheManagerFeatures` asserts `getFeature("p1")` is null after evicting `"f1"`. It checks the key `p1`, not the key it just evicted, so confirm the intent before changing it.
