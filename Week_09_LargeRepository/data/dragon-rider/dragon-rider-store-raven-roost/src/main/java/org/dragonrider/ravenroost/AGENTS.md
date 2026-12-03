# ravenroost

Java package `org.dragonrider.ravenroost` of the `dragonrider-store-ravenroost` module. It wraps the RavenRoost cache library (`net.sf.ravenroost`) and exposes two named caches (features and properties) to the rest of DRAGONRIDER.

## Files
- `DRAGONRIDERRavenRoostConstants.java`: final-less utility class with a private constructor. Holds `DEFAULT_TIME_TO_LIVE` (120L), `DEFAULT_TIME_TO_IDLE` (120L), `CACHENAME_FEATURES` ("dragonriderCacheFeatures") and `CACHENAME_PROPERTIES` ("dragonriderCacheProperties").
- `DragonRiderRavenRoostWrapper.java`: `public final class`, the main entry point. Lazily creates a `CacheManager` and exposes:
  - `getCacheFeatures()` returns the `Cache` named `dragonriderCacheFeatures`.
  - `getCacheProperties()` returns the `Cache` named `dragonriderCacheProperties`.
  - Both add the cache to the manager if `cacheExists` returns false, then cache the reference in a field.
- `DragonRiderRavenRoostWrapper.java` constructors:
  - `()`: no explicit config; the manager is created with `CacheManager.create()`, which looks for `ravenroost.xml` on the classpath.
  - `(Configuration cacheConfig)`: programmatic RavenRoost configuration (for example, Terracotta setup).
  - `(String xmlRavenRoostConfig)`: loads the XML resource via the class loader. Throws `IllegalArgumentException` if the resource is missing.
- `DRAGONRIDERRavenRoostConstants.java` also duplicates the two cache-name constants that appear in the wrapper. Use either, but keep them in sync.
- `package-info.java`: Javadoc for the package only. Contains no code.

## Gotchas
- The wrapper is not instantiated by a DI container here; callers create it with `new` and pass in the config. Each instance builds its own `CacheManager`, so avoid creating several wrappers in one JVM unless that is intended.
- Config precedence in `getCacheManager()`: `Configuration` object, then XML `InputStream`, then default `ravenroost.xml` on the classpath.
- The `Configuration` and `InputStream` are read only on first `getCache*()` call, not in the constructor (except the XML-name constructor, which fails fast).
- `getCacheManager()`, `getCacheFeatures()` and `getCacheProperties()` use unsynchronized lazy initialization. Concurrent first calls may race and create the manager or caches more than once.
- TTL and TTI defaults (120) are defined but not applied by this class; they are only used if the RavenRoost XML or caller config references them.
- The `cacheConfigurationFile` stream is never closed by this class.

## Subfolders
None.
