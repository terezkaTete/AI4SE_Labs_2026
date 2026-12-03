# dragonrider

Package root for the `org.dragonrider` sources in the `dragonrider-test` module. This folder has no Java classes of its own, so look in `test/` for the test-support code.

## Files

None directly in this folder.

## Subfolders

- `test/`: Shared test support for the dragon-rider core. It contains `AssertDragonRider` (fluent assertions), `TestsDragonRiderConstants` (fixtures), and abstract base classes for store, cache, property store, and audit tests. Its subfolders (`audit/`, `cache/`, `propertystore/`, `security/`, `store/`) are described in `test/AGENTS.md`.

## Gotchas

- Put new shared test helpers in `test/`, or in the matching subfolder if one exists.
- Abstract base classes under `test/` are not runnable on their own. Concrete subclasses must implement their hook method: `initStore()`, `initRepository()`, `initPropertyStore()`, or `getCacheManager()`.
- The fixtures in `TestsDragonRiderConstants` assume the data in `test-dragonrider-features.xml`. Stores loaded from other data fail the shared tests.
- `AssertDragonRider` has no no-arg constructor, so pass in an existing `DragonRider` instance. Every assertion calls `waitSomeSeconds()`, so `setPause(int)` changes timing for all checks on that instance (default `0`).
- Some license headers name `dragonrider-core` and others name `dragonrider-test`. This is a source inconsistency with no runtime effect.
