# cache

Caching layer for the DragonRider runecoffer store. It wraps JSR-107 (`javax.cache`) caches for `Feature` and `Property` objects and exposes them through the `DRAGONRIDERCacheManager` interface.

## Files
- `DragonRiderRuneCofferManager.java`: implements `DRAGONRIDERCacheManager` on top of a JSR-107 `CacheManager`.
  - Constants: `CACHENAME_FEATURES = "dragonriderFeatures"`, `CACHENAME_PROPERTIES = "dragonriderProperties"`.
  - Fields: `featuresCache` (`Cache<String, Feature>`) and `propertiesCache` (`Cache<String, Property>`, raw type), both `protected`.
  - Constructors:
    - `()`: does not initialize anything; the caches stay `null`.
    - `(CachingProvider)`: stores the provider and calls `initCaches()`.
    - `(String providerClassName)`: resolves the provider via `initCachingProvider(String)`, then calls `initCaches()`.
  - `initCaches()` gets the `CacheManager` from the provider, then calls `createCacheForFeatures()` and `createCacheForProperties()`.
  - `protected` factories create each cache only if `getCache(name, String.class, X.class)` returns `null`, using `getFeatureCacheConfiguration()` and `getPropertyCacheConfiguration()`.
  - Feature methods: `putFeature(Feature)` (key `getUid()`), `getFeature(String)`, `evictFeature(String)`, `clearFeatures()`, `listCachedFeatureNames()`.
  - Property methods: `putProperty(Property<?>)` (key `getName()`), `getProperty(String)`, `evictProperty(String)`, `clearProperties()`, `listCachedPropertyNames()`.
  - Other: `getNativeCache()` returns `featuresCache`; `getCacheProviderName()` returns `"runecoffer:<cacheName>:<provider>"`.
  - Depends on `org.dragonrider.core.Feature` and `org.dragonrider.property.Property`.
- `package-info.java`: package Javadoc only ("Leverage on JSR107 to implement caches"). No code.

## Gotchas
- Use a constructor that takes a provider or a provider class name. The no-arg constructor leaves `featuresCache` and `propertiesCache` null, and `getNativeCache()` then throws `IllegalArgumentException` (its message is currently just `"Cannot "`).
- `getCacheProviderName()` reads `featuresCache` directly, so it throws a `NullPointerException` if the caches were never initialized.
- Cache names are fixed. If a cache with the same name already exists with different key/value types, the lookup in the `create*` methods may not behave as expected.
- `propertiesCache` uses a raw `Property` type, so callers must handle unchecked conversions.
- The configuration sources (`getFeatureCacheConfiguration()`, `getPropertyCacheConfiguration()`, `initCachingProvider(String)`, `getCacheManager()`, `getFeaturesCache()`, `getPropertiesCache()`) are not in the visible part of the source file. Check the remainder of `DragonRiderRuneCofferManager.java` before changing them.
- Thread-safety is not documented or enforced in the visible code.

## Subfolders
None.
