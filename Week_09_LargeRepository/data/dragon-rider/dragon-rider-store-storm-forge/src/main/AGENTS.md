# main

Main source tree of the `dragon-rider-store-storm-forge` module, holding production code only. The Java sources live under `java/`. This folder has no files of its own.

## Files
- None directly in this folder.

## Subfolders
- `java/`: Source root (`src/main/java`) with the `org/` package tree that holds all module classes. Look here for any code change; see `java/AGENTS.md`.

## Gotchas
- Nothing in `src/main` runs by itself. Read `java/AGENTS.md`, `java/org/AGENTS.md`, and the subfolder files under `org/` before changing code.
- `CacheManagerStormForge` (package `org.dragonrider.stormforge`) is a Hazelcast-backed JCache `CachingProvider` and extends `DragonRiderRuneCofferManager` from `org.dragonrider.cache`.
- Each new `CacheManagerStormForge` starts a new `HazelcastInstance` through `initCachingProvider`. Reuse managers where possible.
- Passing non-null `Properties` to `CacheManagerStormForge` calls `System.setProperties(...)`, which changes JVM-wide system properties.
- `setStormForgeConfig(Config)` only stores the config. Call `initCachingProvider` again to rebuild the provider.
- `initCachingProvider` throws `IllegalStateException` when the config is null, so every constructor path needs a valid `Config`.
- The Javadoc on the `(String xmlConfigFileName, Properties systemProperties)` constructor says `@param stormforgeConfig`, but the parameter is `xmlConfigFileName`. Rely on the signatures.
- Thread-safety and the full cache lifecycle come from `DragonRiderRuneCofferManager` and Hazelcast, not from this folder.
