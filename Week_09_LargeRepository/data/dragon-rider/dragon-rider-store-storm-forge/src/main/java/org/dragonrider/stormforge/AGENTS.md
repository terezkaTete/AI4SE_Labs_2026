# stormforge

Root package `org.dragonrider.stormforge` for the StormForge store module. It holds the Hazelcast-backed `CacheManagerStormForge` and provides the `store` subpackage with the public entry points that use it.

## Files
- `CacheManagerStormForge.java`: public class extending `DragonRiderRuneCofferManager` (from `org.dragonrider.cache`). Builds a Hazelcast-backed JCache `CachingProvider`.
  - Constructors:
    - `()` uses `new XmlConfigBuilder().build()` (default Hazelcast XML config).
    - `(String xmlConfigFileName, Properties systemProperties)` loads the config with `ClasspathXmlConfig`.
    - `(Config stormforgeConfig, Properties systemProperties)` is the primary constructor. If `systemProperties` is non-null, it calls `System.setProperties(...)` (global side effect), stores the config, then calls `initCachingProvider(null)`.
  - `initCachingProvider(String className)` (overrides superclass): throws `IllegalStateException` if config is null; otherwise calls `Hazelcast.newStormForgeInstance(config)`, then `setCachingProvider(HazelcastServerCachingProvider.createCachingProvider(instance))`, and returns it.
  - `getStormForgeConfig()` / `setStormForgeConfig(Config)`: accessors for the Hazelcast `Config`. Setting it does not re-initialize the provider.
- `store/`: see Subfolders.

## Subfolders
- `store/`: `PropertyStoreStormForge` and `RelicVaultStormForge`, the public entry points that build a `CacheManagerStormForge` and wrap the RuneCoffer stores. Look here when changing how stores are constructed or wired to Hazelcast.

## Gotchas
- Hazelcast starts inside the constructor (via `initCachingProvider`), so each construction creates a new `HazelcastInstance`. Reuse managers where possible.
- Passing non-null `Properties` replaces the JVM-wide system properties, not just this manager's settings.
- `setStormForgeConfig` only changes the stored config; the caching provider is not rebuilt until `initCachingProvider` is called again.
- Each constructor path needs a valid `Config`. The no-arg constructor uses the default XML config, and `initCachingProvider` throws if the config is null.
- The Javadoc on the `(String, Properties)` constructor says "@param stormforgeConfig" but the parameter is `xmlConfigFileName`. Rely on the signatures.
- Thread-safety and the full cache lifecycle are defined in `DragonRiderRuneCofferManager` and Hazelcast, not in this folder.
