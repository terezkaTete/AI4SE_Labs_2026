# store

Package `org.dragonrider.stormforge.store`: StormForge-specific entry points (`PropertyStoreStormForge`, `RelicVaultStormForge`) that wrap the RuneCoffer store implementations with a `CacheManagerStormForge` backed by Hazelcast.

## Files
- `PropertyStoreStormForge.java`: public class extending `PropertyStoreRuneCoffer`. Constructors:
  - `()` creates `new CacheManagerStormForge()`.
  - `(String xmlConfigFileName, Properties systemProperties)` creates the cache manager from an XML config file.
  - `(com.hazelcast.config.Config stormforgeConfig, Properties systemProperties)` creates it from a Hazelcast `Config`.
  - `(CacheManagerStormForge cacheManager)` passes the manager to `super(cacheManager)`.
- `RelicVaultStormForge.java`: same shape as `PropertyStoreStormForge` but extends `RelicVaultRuneCoffer`, which implements `org.dragonrider.core.RelicVault`. Only the three public constructors are public; the `CacheManagerStormForge` constructor is `private`, so callers cannot inject a manager directly.

## Collaborators
- `org.dragonrider.stormforge.CacheManagerStormForge`: the `DRAGONRIDERCacheManager` implementation for Hazelcast. Built by every constructor here.
- `org.dragonrider.store.PropertyStoreRuneCoffer` and `org.dragonrider.store.RelicVaultRuneCoffer`: base classes that hold the storage logic.
- `org.dragonrider.cache.DRAGONRIDERCacheManager`: interface referenced in Javadoc.

## Gotchas
- Instantiation is direct (`new`); no annotations or DI are used in these files.
- The no-arg and `(String, Properties)` constructors create a `CacheManagerStormForge` each time, so Hazelcast initialization happens at construction. Reuse instances where possible.
- The `(String xmlConfigFileName, Properties systemProperties)` and `(Config, Properties)` constructors have Javadoc that says "Default constructor" and "Leverage on RUNECOFFER", which is copied and inaccurate. Rely on the signatures.
- `PropertyStoreStormForge` exposes a public `CacheManagerStormForge` constructor, but `RelicVaultStormForge` keeps it private.
- Thread-safety and the exact Hazelcast lifecycle are defined in the superclasses and `CacheManagerStormForge`, not in this folder.

## Subfolders
- None.
