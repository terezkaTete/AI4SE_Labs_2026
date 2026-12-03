# org

Top-level package directory `org` of the dragon-rider-store-storm-forge module's `src/main/java` tree. It holds no Java files itself. All code sits in the `dragonrider/` package subtree.

## Files
- None directly in this folder.

## Subfolders
- `dragonrider/`: package `org.dragonrider`, which has no Java files of its own. Look here for the package root, then continue into `stormforge/` for the StormForge cache manager and stores.
- `dragonrider/stormforge/` (via `dragonrider/AGENTS.md`): package `org.dragonrider.stormforge`. Contains `CacheManagerStormForge`, a Hazelcast-backed JCache `CachingProvider` that extends `DragonRiderRuneCofferManager` from `org.dragonrider.cache`. Also contains `store/` with `PropertyStoreStormForge` and `RelicVaultStormForge`. Look there for Hazelcast configuration or store construction.

## Gotchas
- Nothing in this folder runs by itself. Package-level behavior is defined in the subfolders, so read `dragonrider/AGENTS.md` and its own subfolder file before changing code.
- Each new `CacheManagerStormForge` starts a new `HazelcastInstance` through `initCachingProvider`. Reuse managers where possible.
- Passing non-null `Properties` to `CacheManagerStormForge` calls `System.setProperties(...)`, which changes JVM-wide system properties.
- `setStormForgeConfig(Config)` only stores the config. Call `initCachingProvider` again to rebuild the provider.
- `initCachingProvider` throws `IllegalStateException` when the config is null, so every constructor path needs a valid `Config`.
- The Javadoc on the `(String xmlConfigFileName, Properties systemProperties)` constructor says `@param stormforgeConfig`, but the parameter is `xmlConfigFileName`. Rely on the signatures.
- Thread-safety and the full cache lifecycle come from `DragonRiderRuneCofferManager` and Hazelcast, not from this folder.
