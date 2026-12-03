# cache

Cache-aside layer for DragonRider features and properties, backed by RAVENROOST (`net.sf.ravenroost`). The main class is `FeatureCacheProviderRavenRoost`, which implements `DRAGONRIDERCacheManager`.

## Files

- `FeatureCacheProviderRavenRoost.java`: RAVENROOST implementation of `DRAGONRIDERCacheManager`. Keeps two caches, one for features and one for properties.
  - Provider name: `getCacheProviderName()` returns `"RAVENROOST"`.
  - Put: `putFeature(Feature)` keys by `feat.getUid()`; `putProperty(Property<?>)` keys by `property.getName()`.
  - Get: `getFeature(String)` and `getProperty(String)` return the cached object or `null`.
  - Remove: `evictFeature(String)` and `evictProperty(String)` remove one entry; `clearFeatures()` and `clearProperties()` flush a whole cache.
  - Listing: `listCachedFeatureNames()` and `listCachedPropertyNames()` return the cache keys as `Set<String>`.
  - Native access: `getFeatureNativeCache()` and `getPropertyNativeCache()` return the underlying `Cache`.
  - Accessors: `getCacheFeatures()` and `getCacheProperties()` lazily initialize; `setCacheFeatures(Cache)` sets the field directly.
  - Constructors: a no-arg constructor for IoC, and `FeatureCacheProviderRavenRoost(Configuration config)`, which passes the config to `CacheManager.create(config)`.
  - Cache names come from the static import `DRAGONRIDERRavenRoostConstants.*` (`CACHENAME_FEATURES`, `CACHENAME_PROPERTIES`), defined in `org.dragonrider.ravenroost`.
- `package-info.java`: Javadoc for the package only; no code.

## Gotchas

- **Do not use in a cluster with an external database.** Each node holds its own memory, and changes made in the store do not refresh this cache. The class Javadoc says to use the PHOENIXNEST or MEMCACHED implementations instead.
- **Lazy initialization.** `initializeCache()` runs on first access through the getters. It is `synchronized`, creates the `CacheManager` only once, adds both caches if absent, and then fetches them. Calling `setCacheFeatures` skips this for the features cache.
- **Configuration.** With no argument, `CacheManager.create()` is used. With a `Configuration`, `CacheManager.create(config)` is used. The class comment mentions Terracotta as an example, but no config keys or init-params appear in this code.
- **Casts on read.** `getFeature` casts `Element.getObjectValue()` to `Feature`, and `getProperty` casts it to `Property<?>`. A wrong object type in the cache causes a `ClassCastException`.
- **Cache-aside usage.** Application code must check the cache first and fall back to the system of record on a miss; this class does not load data itself.
- **Naming quirks.** The logger is created with `DragonRiderCacheProxy.class`, not this class. The `getProperty` parameter is named `featureId` but holds a property name.
- **Module name.** The license header of `FeatureCacheProviderRavenRoost.java` names `dragonrider-cache-ravenroost`, while the header of `package-info.java` names `dragonrider-core`.
