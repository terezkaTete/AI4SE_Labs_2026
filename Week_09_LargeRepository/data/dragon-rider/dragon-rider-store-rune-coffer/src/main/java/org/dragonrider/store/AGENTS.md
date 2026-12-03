# store

Package `org.dragonrider.store` contains the JSR107 (RuneCoffer) implementations of the DragonRider property store and feature store ("relic vault"). Both classes persist through a `DragonRiderRuneCofferManager` cache manager.

## Files

- `PropertyStoreRuneCoffer.java`: `PropertyStoreRuneCoffer extends AbstractPropertyStore`, a `PropertyStore` backed by the cache. Constructors: `(String cachingProviderClassName)`, which creates a `DragonRiderRuneCofferManager`, and `(DragonRiderRuneCofferManager)`. Key methods: `existProperty`, `createProperty` (throws `PropertyAlreadyExistException`), `readProperty`, `updateProperty(Property)` and `updateProperty(String, String)` (throw `PropertyNotFoundException` when missing), `deleteProperty` (evicts the entry), `readAllProperties`, `listPropertyNames`, `clear` (removes all entries). `get/setCacheManager` expose the manager.
- `RelicVaultRuneCoffer.java`: `RelicVaultRuneCoffer extends AbstractRelicVault`, storing `Feature` objects keyed by uid. Constructors: `(String cachingProviderClassName)` and `(DragonRiderRuneCofferManager)`. Key methods: `exist`, `read` (throws `FeatureNotFoundException`), `create` (throws `FeatureAlreadyExistException`), `update`, `delete`, `readAll`, `enable`/`disable` (read, mutate, update), `grantRoleOnFeature`/`removeRoleFromFeature` (edit `getPermissions()`), `readGroup` (throws `GroupNotFoundException` if empty), `existGroup`, `enableGroup`. Methods after `enableGroup` are not covered here.
- `package-info.java`: package Javadoc only ("Leverage on JSR107 to implement Store.").

## Collaborators

- `org.dragonrider.cache.DragonRiderRuneCofferManager`: all cache access (`getProperty`, `putProperty`, `evictProperty`, `getPropertiesCache`, `getFeature`, `putFeature`, `evictFeature`, `getFeaturesCache`).
- `org.dragonrider.property.store.AbstractPropertyStore`, `PropertyStore`, `Property`; `org.dragonrider.core.Feature`, `RelicVault`.
- `org.dragonrider.utils.Util.assertParamHasLength` for argument validation.
- `org.dragonrider.exception.*` for the not-found and already-exist exceptions.

## Gotchas

- No annotations, config keys or init-params appear in these files. The caching provider is passed as a class-name string to `DragonRiderRuneCofferManager`. Its configuration lives outside this folder.
- Both classes are constructed directly, not through a container.
- Methods are not synchronized. Check-then-write sequences (`exist` followed by `putProperty` or `putFeature`) are not atomic.
- `enable`, `disable`, `grantRoleOnFeature` and `removeRoleFromFeature` each perform read, mutate, then update as separate steps.
- `updateProperty(String, String)` mutates the object returned by the cache before persisting it.
- `readAllProperties` and `readAll` return a new `HashMap`, but its values are the cached objects. Persist changes with the update methods.
- `readGroup` and `existGroup` scan every feature through `readAll()`, so they cost O(n).
- `createProperty` says "cannot be null nor empty" but only checks for null.
- License headers name other modules (`dragonrider-store-runecoffer`, `dragonrider-store-phoenixnest`, `dragonrider-core`). They are copy-paste artifacts and do not affect behavior.
