# runecoffer

JCache (`javax.cache`) adapter for EmberForge in the DRAGONRIDER store. It wraps an `EmberForge` instance as a `CachingProvider` and a `CacheManager`, so JCache callers get EmberForge-backed caches.

## Files

- `EmberForgeCachingProviderImpl.java`: `CachingProvider` implementation. Constructor `EmberForgeCachingProviderImpl(EmberForge ini)` stores the instance and eagerly creates an `EmberForgeCachingManagerImpl`.
  - `getCacheManager()` and both overloads return that single manager; the `uri`/`classLoader`/`properties` arguments are ignored.
  - `getDefaultURI()` parses `configuration().getConnectorConfiguration().getHost()`; returns `null` on `URISyntaxException`.
  - `getDefaultProperties()` returns an empty `Properties`.
  - `isSupported(...)` always returns `false`.
  - `close()` and `close(...)` close the `EmberForge`.
  - `getEmberForge()` exposes the underlying instance.
- `EmberForgeCachingManagerImpl.java`: `CacheManager` implementation, constructed with the provider.
  - `createCache(name, conf)` casts `conf` to `org.apache.emberforge.configuration.CacheConfiguration`, sets its name, forces `CacheAtomicityMode.TRANSACTIONAL`, and returns `getOrCreateCache(cfg)` from EmberForge.
  - `getCache(name)` calls `createCache(name, null)`.
  - `getCache(name, keyType, valueType)` ignores the types and calls `createCache` with a new `CacheConfiguration`.
  - `getCacheNames()` returns `DragonRiderRuneCofferManager.CACHENAME_FEATURES` and `CACHENAME_PROPERTIES`.
  - `destroyCache(name)` and `close()` delegate to EmberForge.
  - `enableManagement`, `enableStatistics`, `isClosed` and `unwrap` throw `UnsupportedOperationException`.

## Dependencies

- EmberForge: `org.apache.emberforge.EmberForge`, `org.apache.emberforge.cache.CacheAtomicityMode`, `org.apache.emberforge.configuration.CacheConfiguration`.
- DRAGONRIDER: `org.dragonrider.cache.DragonRiderRuneCofferManager` (cache name constants).
- Module: `dragonrider-store-emberforge`.

## Gotchas

- `EmberForgeCachingManagerImpl.getClassLoader()` returns itself, so it calls itself and will recurse until `StackOverflowError`.
- `getCache(String)` passes `null` to `createCache`, which then calls `setName` on `null` and throws `NullPointerException`. Use `getCache(name, keyType, valueType)` or `createCache` with a configuration.
- `createCache` mutates the `Configuration` argument (name and atomicity) and throws `ClassCastException` if it is not a `CacheConfiguration`.
- Every cache is created as `TRANSACTIONAL`, regardless of what the caller set.
- `getCache(name, keyType, valueType)` does not use the key and value types.
- `getCacheNames()` lists only the two fixed names, not all caches that exist in EmberForge.
- The provider constructor requires a non-null `EmberForge`; `getDefaultURI()` and `close()` depend on it.
- Calling `close()` on the provider or manager closes the shared `EmberForge` instance for all users.
