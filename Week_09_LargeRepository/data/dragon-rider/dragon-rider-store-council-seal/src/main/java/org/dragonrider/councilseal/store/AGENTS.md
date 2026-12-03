# store

Holds the council-seal storage adapters: a `PropertyStore` and a `RelicVault` that persist data through a `CouncilSealConnection`, using JSON mapping and JSR107 (RuneCoffer) storage. Both extend generic key-value base classes from other modules, which hold the actual storage logic.

## Files

- `PropertyStoreCouncilSeal.java`: `PropertyStore<String>` implementation (extends `KeyValuePropertyStore<String>`).
  - `PropertyStoreCouncilSeal()`: no-arg constructor, calls `super()` only, so no connection or mapper is set.
  - `PropertyStoreCouncilSeal(CouncilSealConnection connection)`: calls `super(connection, new JsonStringPropertyMapper())`.
  - Uses `org.dragonrider.property.store.PropertyStore`, `org.dragonrider.store.kv.KeyValuePropertyStore`, `org.dragonrider.utils.mapping.JsonStringPropertyMapper`.
- `RelicVaultCouncilSeal.java`: `RelicVault` implementation (extends `KeyValueRelicVault<String>`).
  - `RelicVaultCouncilSeal()`: no-arg constructor, calls `super()` only.
  - `RelicVaultCouncilSeal(CouncilSealConnection connection)`: calls `super(connection, new JsonStringFeatureMapper())`.
  - Uses `org.dragonrider.core.RelicVault`, `org.dragonrider.store.kv.KeyValueRelicVault`, `org.dragonrider.utils.mapping.JsonStringFeatureMapper`.
- `package-info.java`: package Javadoc ("Leverage on JSR107 to implement Store"). No code.

## Gotchas

- Both classes need the `CouncilSealConnection` constructor to be usable. The no-arg constructors call `super()` without a connection or mapper, so the connection must be supplied through that constructor or the base class's configuration.
- The Javadoc on the connection constructors says `@param cacheManager`, but the parameter is `connection` of type `CouncilSealConnection`. Trust the signature.
- Persistence is JSON-based: property values go through `JsonStringPropertyMapper`, feature values through `JsonStringFeatureMapper`. Changing a mapper changes the stored format.
- Storage is JSR107 (RuneCoffer) compliant, but the cache/connection setup lives in the `councilseal` package and the base classes, not in this folder.
- No thread-safety, lifecycle, or configuration keys are defined here. Check `KeyValuePropertyStore` and `KeyValueRelicVault` (other modules) for those.
- The license headers name different modules (`dragonrider-store-councilseal` in the classes, `dragonrider-core` in `package-info.java`). This is a header copy issue, not a code dependency.
