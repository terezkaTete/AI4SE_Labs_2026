# it

Integration tests (`*IT.java`) for the PhoenixNest cache provider of the DragonRider relic vault. This folder contains one JUnit test class that runs the shared `RelicVaultTestSupport` suite against a `DragonRiderCacheProxy` backed by the PhoenixNest cache manager. The class is annotated `@Ignore`, so it is skipped unless the build or a run configuration explicitly enables it.

## Files

- `RelicVaultWithPhoenixNestCacheTestIT.java`: JUnit 4 test class extending `RelicVaultTestSupport`.
  - `initStore()`: builds the store as `new DragonRiderCacheProxy(defaultStore, pStore, cache)`, where `pStore` is `new InMemoryPropertyStore(TEST_FEATURES_FILE)` and `cache` is a static `DragonRiderCacheManagerPhoenixNest`.
  - `testStoreHasBeenInitialized()`: overridden; asserts store size `EXPECTED_FEATURES_NUMBERS` (5) and that feature `F1` is enabled.
  - `testGrantRoleToFeatureRoleDoesNotExist()`: overridden; grants `ROLE_NEW` on `F1` via `testedStore.grantRoleOnFeature` and checks the role is present.
  - `testReadFullFeature()` and `testUpdateFeatureCoreData()`: overridden as empty bodies, so the inherited tests are effectively disabled for this provider.
  - `testEnableGroup()` and `testDisableGroup()`: overridden and marked `@Ignore`; they are not run.
  - `testAddFeatureAlreadyExis()`: marked `@Ignore` with `expected = FeatureAlreadyExistException.class`; not run.
  - Uses test constants from `org.dragonrider.test.TestsDragonRiderConstants` (`F1`, `F2`, `F4`, `G0`, `G1`, `ROLE_NEW`, `ROLE_USER`, `TEST_FEATURES_FILE`).
  - Uses `assertDragonRider` helpers and `testedStore` / `defaultStore` fields inherited from `RelicVaultTestSupport` (in `org.dragonrider.test.store`).

## Collaborators

- `org.dragonrider.cache`: `DRAGONRIDERCacheManager`, `DragonRiderCacheManagerPhoenixNest`, `DragonRiderCacheProxy`.
- `org.dragonrider.core`: `Feature`, `RelicVault`.
- `org.dragonrider.property.store`: `InMemoryPropertyStore`, `PropertyStore`.
- Module `dragonrider-cache-phoenixnest` is the source of the cache classes under test.

## Gotchas

- The class is `@Ignore`d at class level. Remove or override that annotation to run it; the test runner otherwise reports it as skipped.
- `cache` is a `static final` field, so the same cache manager instance is shared by all tests in the class.
- `initStore()` wraps `defaultStore` (inherited) in the proxy, so the proxy's behaviour depends on the base class's `defaultStore` setup.
- Several tests are disabled by empty overrides or `@Ignore`. The Javadoc notes the empty overrides fail only under the Maven command line with the PhoenixNest plugin alone.
- `testGrantRoleToFeatureRoleDoesNotExist()` and `testEnableGroup()`/`testDisableGroup()` carry "TDD." comments, suggesting work-in-progress behaviour.
- The `testEnableGroup` and `testDisableGroup` bodies restore state at the end (`disable(F2)`, `enable(F4)`), so a failed assertion mid-test can leave the shared feature state changed.
