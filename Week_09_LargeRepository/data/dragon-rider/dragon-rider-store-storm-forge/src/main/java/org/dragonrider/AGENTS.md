# dragonrider

Package root `org.dragonrider` of the dragon-rider-store-storm-forge module. This folder has no Java files of its own. The code lives in the `stormforge` subpackage.

## Files
- None directly in this folder.

## Subfolders
- `stormforge/`: package `org.dragonrider.stormforge`. Contains `CacheManagerStormForge`, a Hazelcast-backed JCache `CachingProvider` that extends `DragonRiderRuneCofferManager` (from `org.dragonrider.cache`). Also contains `store/` with `PropertyStoreStormForge` and `RelicVaultStormForge`. Look here for the StormForge cache manager, Hazelcast configuration, or how stores are constructed.

## Gotchas
- Hazelcast starts inside the `CacheManagerStormForge` constructor path (via `initCachingProvider`). Each new manager creates a new `HazelcastInstance`, so reuse managers where possible.
- Passing non-null `Properties` to `CacheManagerStormForge` calls `System.setProperties(...)`, which changes JVM-wide system properties, not only this manager's settings.
- `setStormForgeConfig(Config)` only stores the config. Call `initCachingProvider` again to rebuild the provider.
- `initCachingProvider` throws `IllegalStateException` if the config is null. Every constructor path needs a valid `Config`.
- The Javadoc on the `(String xmlConfigFileName, Properties systemProperties)` constructor says `@param stormforgeConfig`, but the parameter is `xmlConfigFileName`. Rely on the signatures.
- Thread-safety and the full cache lifecycle are defined by `DragonRiderRuneCofferManager` and Hazelcast, not by this folder.
