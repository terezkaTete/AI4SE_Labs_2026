# cache

Tests for the caching layer in `org.dragonrider.cache`: `DragonRiderCacheProxy`, which sits in front of a relic vault and property store, `InMemoryCacheManager`, and `Store2CachePollingScheduler`, which refreshes the cache from the store. Tests run in the `dragonrider-core` module.

## Files

- **CacheProxyTest.java**: Unit tests for `DragonRiderCacheProxy` without polling. Covers null-target exceptions, `setCacheManager`, `setTargetPropertyStore`, `setTargetRelicVault`, `createProperty`, `readProperty(name, default)`, `updateProperty`, `deleteProperty`, `importProperties`, `importFeatures`, and `clear`. Also checks `DragonRider.getCacheProxy()`, which is null by default and after `setEnableAudit(true)`.
- **CacheProxyWithPollingTest.java**: Tests `startPolling(long)`, `stopPolling()`, `createSchema()`, `exist(name)`, `getStore2CachePoller()`, and `setStore2CachePoller(...)`. Also tests `Store2CachePollingScheduler` with `start(long)`, `get/setInitialDelay`, and `get/setPollingDelay`. Includes a concurrency test that runs 20 threads reading `cacheManager.getProperty("a")` during polling.
- **InMemoryCacheTest.java**: Extends `CoreRelicVaultTestSupport` and builds the proxy in `initStore()` from `InMemoryRelicVault("dragonrider.xml")`, `InMemoryPropertyStore("dragonrider.xml")`, and `InMemoryCacheManager`. Tests `InMemoryCacheManager` methods: `putFeature`, `putProperty`, `getFeature`, `getFeatureNativeCache`, `getPropertyNativeCache`, `clearProperties`, `evictProperty`, `listCachedFeatureNames`, `listCachedPropertyNames`, and `getCacheProviderName`. The file is truncated in the source, so later tests are not described here.

## Gotchas

- `new DragonRiderCacheProxy()` leaves the relic vault, property store, and cache manager unset. `getTargetRelicVault()`, `getTargetPropertyStore()`, and `getCacheManager()` throw `IllegalArgumentException` until the matching setter is called.
- A proxy can be built with a `null` property store, as `testExistBis` does, and `exist(...)` still works.
- `startPolling` on a proxy with no poller configured throws `IllegalStateException`. `stopPolling` on a fresh proxy also throws `IllegalStateException`.
- `putFeature` and `putProperty` reject `null` and empty identifiers. Feature UIDs and property names must be non-empty, or `IllegalArgumentException` is thrown.
- Polling tests depend on `Thread.sleep` timing (100 to 200 ms windows). They can be flaky on slow or loaded machines.
- Test fixtures pass `"dragonrider.xml"` to the in-memory stores' constructors. Keep this in mind when reproducing failures.
