# store

Holds the EmberForge-backed implementations of the DragonRider `RelicVault` and `PropertyStoreRuneCoffer` store classes. Both classes are thin adapters: they add EmberForge-specific constructors and delegate all storage logic to the RuneCoffer base classes.

## Files

- `RelicVaultEmberForge.java`: `public class RelicVaultEmberForge extends RelicVaultRuneCoffer`. Store implementation backed by EmberForge.
  - Public constructors:
    - `RelicVaultEmberForge()`: uses `new DragonRiderCacheManagerEmberForge()`.
    - `RelicVaultEmberForge(String xmlConfigFileName)`: XML config file name passed to the cache manager.
    - `RelicVaultEmberForge(EmberForgeConfiguration emberforgeConfig)`: configuration object passed to the cache manager.
    - `RelicVaultEmberForge(EmberForge emberforge)`: existing EmberForge instance passed to the cache manager.
  - Private constructor `RelicVaultEmberForge(DragonRiderCacheManagerEmberForge)` calls `super(cacheManager)`. All public constructors funnel into it.
  - Works with: `DragonRiderCacheManagerEmberForge`, `RelicVaultRuneCoffer`, `org.apache.emberforge.EmberForge`, `EmberForgeConfiguration`.

- `PropertyStoreEmberForge.java`: `public class PropertyStoreEmberForge extends PropertyStoreRuneCoffer`. Same constructor set and delegation pattern as `RelicVaultEmberForge`, applied to the property-store base class.
  - Public constructors: no-arg, `String xmlConfigFileName`, `EmberForgeConfiguration`, `EmberForge`.
  - Private constructor takes `DragonRiderCacheManagerEmberForge` and calls `super(cacheManager)`.
  - Works with: `DragonRiderCacheManagerEmberForge`, `PropertyStoreRuneCoffer`.

## Gotchas

- Both classes have no logic of their own. Storage behavior, caching, and lifecycle live in `RelicVaultRuneCoffer`, `PropertyStoreRuneCoffer`, and `DragonRiderCacheManagerEmberForge`. Debug there, not here.
- Constructor choice determines how EmberForge is configured: a file name, an `EmberForgeConfiguration`, or a live `EmberForge` instance. The no-arg constructor uses the cache manager's default setup.
- The private constructor is not callable from outside the class; use one of the public overloads.
- Javadoc in these files is copied from the Hazelcast and "stormforge" variants and still refers to Hazelcast and RUNECOFFER. Those comments do not describe EmberForge behavior.
- Thread-safety and cache lifecycle are not defined in this folder. Check the base classes and cache manager.
