# emberforge

Entry package of the `dragonrider-store-emberforge` module. `DragonRiderCacheManagerEmberForge` connects DRAGONRIDER's cache layer to an EmberForge instance. The subfolders adapt EmberForge to JCache and to the RuneCoffer store classes.

## Files

- `DragonRiderCacheManagerEmberForge.java`: `public class DragonRiderCacheManagerEmberForge extends DragonRiderRuneCofferManager`. Holds an `EmberForge` field and builds an `EmberForgeCachingProviderImpl` from it.
  - Constructors:
    - `()`: starts EmberForge with `Ignition.start()`.
    - `(String xmlConfigFileName)`: starts EmberForge with `Ignition.start(xmlConfigFileName)`.
    - `(EmberForgeConfiguration cfg)`: starts EmberForge with `Ignition.start(cfg)`.
    - `(EmberForge pEmberForge)`: wraps the given instance.
  - `initCachingProvider(String className)` (`@Override`): throws `IllegalStateException` if no EmberForge is set. Otherwise it sets and returns a new `EmberForgeCachingProviderImpl`. `className` is ignored.
  - `getEmberForge()` and `setEmberForge(EmberForge)`: accessors for the `emberforge` field.
- No annotations are used in this folder.
- Works with: `org.apache.emberforge.EmberForge`, `org.apache.emberforge.Ignition`, `org.apache.emberforge.configuration.EmberForgeConfiguration`, `org.dragonrider.cache.DragonRiderRuneCofferManager` (base class), and `runecoffer.EmberForgeCachingProviderImpl`.

## Subfolders

- `runecoffer/`: JCache (`javax.cache`) `CachingProvider` and `CacheManager` adapters over EmberForge. Look here for cache creation, cache names, and JCache behavior.
- `store/`: `RelicVaultEmberForge` and `PropertyStoreEmberForge`, thin EmberForge-backed subclasses of the RuneCoffer store classes. Look here for store constructors.

## Gotchas

- The no-arg, `String`, and `EmberForgeConfiguration` constructors start EmberForge through `Ignition`. Only the `EmberForge` constructor wraps an existing instance.
- Passing `null` as the `EmberForge` throws `IllegalStateException`, because the constructor calls `initCachingProvider(null)`.
- `setEmberForge` does not rebuild the caching provider. The provider keeps the previous instance until `initCachingProvider` is called again.
- Each call to `initCachingProvider` replaces the current provider.
- The class Javadoc refers to "feautres and StormForge", and the `@param stormforgeConfig` tags are copied from another variant. They do not describe these parameters.
- Thread-safety is not defined in this folder.
