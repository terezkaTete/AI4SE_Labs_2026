# java

Source root for the `dragon-rider-store-storm-forge` module's main code (`src/main/java`). This folder has no Java files of its own. All classes sit in the `org/` package tree.

## Files
- None directly in this folder.

## Subfolders
- `org/`: Top-level package directory `org`, with no Java files of its own. Look here to reach `org/dragonrider/` and then `org/dragonrider/stormforge/` (see `org/AGENTS.md`).

## Gotchas
- Nothing in this tree runs by itself. Read `org/AGENTS.md` and its subfolder AGENTS.md files before changing code.
- `CacheManagerStormForge` (package `org.dragonrider.stormforge`) is a Hazelcast-backed JCache `CachingProvider` that extends `DragonRiderRuneCofferManager` from `org.dragonrider.cache`.
- Each new `CacheManagerStormForge` starts a new `HazelcastInstance` through `initCachingProvider`. Reuse managers where possible.
- Passing non-null `Properties` to `CacheManagerStormForge` calls `System.setProperties(...)`, which changes JVM-wide system properties.
- `setStormForgeConfig(Config)` only stores the config. Call `initCachingProvider` again to rebuild the provider.
- `initCachingProvider` throws `IllegalStateException` when the config is null, so every constructor path needs a valid `Config`.
- The Javadoc on the `(String xmlConfigFileName, Properties systemProperties)` constructor says `@param stormforgeConfig`, but the parameter is `xmlConfigFileName`. Rely on the signatures.
- Thread-safety and the full cache lifecycle come from `DragonRiderRuneCofferManager` and Hazelcast, not from this folder.
