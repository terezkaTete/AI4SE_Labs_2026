# dragonrider

Root package `org.dragonrider` of the `dragonrider-store-raven-roost` module. This folder holds no classes directly. It groups the RAVENROOST-backed cache and store implementations, which connect DRAGONRIDER core APIs to the RavenRoost cache library (`net.sf.ravenroost`).

## Files

- None directly in this folder. See the subfolders below.

## Subfolders

- `cache/`: `FeatureCacheProviderRavenRoost`, a cache-aside `DRAGONRIDERCacheManager` for features and properties. Look here for cache get, put, evict, and lazy-init behavior.
- `ravenroost/`: `DragonRiderRavenRoostWrapper`, which creates the RavenRoost `CacheManager` and returns the named `Cache` objects, plus `DRAGONRIDERRavenRoostConstants` (cache names, TTL/TTI defaults). Look here for cache setup and configuration.
- `store/`: `RelicVaultRavenRoost` (features), `PropertyStoreRavenRoost` (properties), and `EventRepositoryRavenRoost` (audit, stub). Look here for feature and property persistence.

Dependencies: `store` uses `ravenroost.DragonRiderRavenRoostWrapper`. `cache` uses the RavenRoost `CacheManager` directly.

## Gotchas

- No DI container wires the classes in `ravenroost` or `store`; they are created with `new`. Each wrapper builds its own `CacheManager`, so avoid creating several per JVM unless intended. `FeatureCacheProviderRavenRoost` has a no-arg constructor documented as intended for IoC.
- Config precedence in the wrapper: a `Configuration` object, then an XML `InputStream`, then `ravenroost.xml` on the classpath. Config is read on the first cache access. The XML-name constructor is the exception: it fails fast with `IllegalArgumentException` if the resource is missing.
- Lazy initialization is not uniform. `DragonRiderRavenRoostWrapper` getters are unsynchronized, so concurrent first calls can create the manager or caches more than once. `FeatureCacheProviderRavenRoost.initializeCache()` is `synchronized`.
- The caches are in-memory and per node. Do not use them in a cluster with an external database, because store changes do not refresh them. Application code must check the cache first and fall back to the store on a miss, since the cache does not load data itself.
- Values are stored as `Element` objects and read back with casts to `Feature` or `Property<?>`. A wrong type causes a `ClassCastException`.
- Read-modify-write operations in `RelicVaultRavenRoost` (`enable`, `disable`, `grantRoleOnFeature`, `removeRoleFromFeature`) are not synchronized.
- `readGroup` throws `GroupNotFoundException` when nothing matches, rather than returning an empty map.
- `EventRepositoryRavenRoost` is a stub. `saveEvent` returns `false` and the read methods return `null`. Do not rely on it for audit persistence.
- The cache-name constants are duplicated in `DRAGONRIDERRavenRoostConstants` and `DragonRiderRavenRoostWrapper`. Keep them in sync.
- The TTL and TTI defaults (120) are declared but not applied by the code shown.
- License headers and `package-info.java` files name mismatched modules (for example `dragonrider-cache-ravenroost` versus `dragonrider-core`). This does not affect behavior.
