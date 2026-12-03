# dragonrider

This folder is the root package `org.dragonrider` of the runecoffer store module. It contains no Java files of its own; the implementation lives in the `cache` and `store` subpackages.

## Files

- None directly in this folder.

## Subfolders

- `cache/`: JSR-107 cache wrapper (`DragonRiderRuneCofferManager`) for `Feature` and `Property` objects. Look here for cache names, provider setup, and the cache-manager API.
- `store/`: `PropertyStoreRuneCoffer` and `RelicVaultRuneCoffer`, the cache-backed property store and feature store. Look here for persistence and CRUD behavior.

## Gotchas

- Nothing in this folder is instantiated by a container. The store classes are constructed directly, and their caching provider is passed as a class-name string to `DragonRiderRuneCofferManager`.
- No annotations, config keys, or init-params appear in the code under this folder. Provider configuration lives outside it.
- `cache/DragonRiderRuneCofferManager` has a no-arg constructor that leaves its caches `null`. Use the provider or provider-class-name constructors.
- Store methods are not synchronized, and check-then-write sequences (`exist` followed by `create` or `put`) are not atomic. Thread-safety is not documented.
- Several store operations are read-mutate-update sequences with no atomicity (`enable`, `disable`, `grantRoleOnFeature`, `removeRoleFromFeature`, `updateProperty(String, String)`).
- `readGroup`, `existGroup`, and the `readAll` family scan the cache, so they cost O(n). Cached objects are returned by reference, so changes must be persisted through the update methods.
- The classes referenced by the subpackages (`org.dragonrider.core`, `org.dragonrider.property`, `org.dragonrider.exception`, `org.dragonrider.utils`) are not in this folder. Check the other modules when tracing them.
