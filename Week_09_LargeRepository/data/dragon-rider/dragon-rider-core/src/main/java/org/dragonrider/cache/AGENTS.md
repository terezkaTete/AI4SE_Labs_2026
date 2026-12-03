# cache

Caching layer for DragonRider feature (`RelicVault`) and property (`PropertyStore`) reads. Wraps the target stores with a proxy that serves reads from a `DRAGONRIDERCacheManager` and evicts entries on writes. Optionally refreshes the cache by polling the target stores.

## Files
- `DRAGONRIDERCacheManager.java` - interface for the cache layer. Key methods: `putFeature(Feature)`, `putProperty(Property<?>)`, `getFeature(String)`, `getProperty(String)`, `evictFeature(String)`, `evictProperty(String)`, `clearFeatures()`, `clearProperties()`, `listCachedFeatureNames()`, `getCacheProviderName()`, `getFeatureNativeCache()`, `getPropertyNativeCache()`.
- `DragonRiderCacheProxy.java` - implements `RelicVault` and `PropertyStore`. Reads check the cache first and fall back to the target store. Writes (`create`, `update`, `delete`, `enable`, `disable`, `grantRoleOnFeature`, ...) go to the target, then evict or put the cache entry. Constructors: no-arg (for IoC; the target stores and cache must then be set through setters) and `(RelicVault, PropertyStore, DRAGONRIDERCacheManager)`. Methods `startPolling(long)` and `stopPolling()` throw `IllegalStateException` if no poller exists.
- `InMemoryCacheManager.java` - `DRAGONRIDERCacheManager` backed by two `WeakHashMap`s. Constants: `DEFAULT_CACHENAME = "dragonrider-cache"`. Constructors: `()` uses TTL `DEFAULT_TTL` (3600 s), `(long timeToLive)` in seconds. `getCacheProviderName()` returns `"InMemory"`. `putFeature(Feature, long ttl)` and `putProperty(Property<?>, long ttl)` take a per-entry TTL.
- `InMemoryCacheEntry.java` - immutable-value wrapper `<T>` holding the object, insertion time, and TTL. `DEFAULT_TTL = 3600L` seconds, `TO_MILLIS = 1000L`. `hasReachTimeToLive()` is the expiry check.
- `Store2CachePollingScheduler.java` - runs `Store2CachePollingWorker` on a single daemon thread (`DragonRider_Store2CachePollingWorker`) via `scheduleWithFixedDelay`. Properties: `pollingDelay` (default 10000 ms), `initialDelay` (default 0). Methods: `start()`, `start(long delay)`, `stop()`.
- `Store2CachePollingWorker.java` - `Runnable` that calls `readAll()` and `readAllProperties()` on the source stores, then clears and refills the cache. Exceptions are printed with `printStackTrace()` and not rethrown.
- `package-info.java` - package Javadoc.

## Gotchas
- `InMemoryCacheManager` is per-JVM. Do not use it with a shared database and multiple nodes: writes on one node do not refresh the others. Use the PHOENIXNEST or MEMCACHED implementations mentioned in the Javadoc instead.
- Expiry is lazy. `getFeature`/`getProperty` evict an entry only when it is read after its TTL.
- `putFeature` and `putProperty` throw `IllegalArgumentException` for null objects or null/empty identifiers.
- `WeakHashMap` keys are weakly referenced, so entries can disappear under GC pressure.
- `readAll()` and `readAllGroups()` on the proxy bypass the cache.
- The polling worker clears the cache before refilling it. Concurrent readers can see a temporarily empty cache. If the store read fails, the cache is left unchanged.
- When the worker is built from a proxy (`Store2CachePollingWorker(DragonRiderCacheProxy)`), it creates a new `InMemoryCacheManager` on each run and passes it back via `setCacheManager`. Check which manager is active when debugging.
- `stop()` shuts the executor down and sets it to null. Calling `start()` after `stop()` throws a `NullPointerException`.

## Subfolders
(none)
