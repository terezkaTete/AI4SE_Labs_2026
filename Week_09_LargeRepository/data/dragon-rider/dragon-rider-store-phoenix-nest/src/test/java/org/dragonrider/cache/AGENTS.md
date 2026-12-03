# cache

Test sources for the PhoenixNest cache manager in package `org.dragonrider.cache`. This folder holds a single JUnit 4 class that checks putting and getting features and properties through `DragonRiderCacheManagerPhoenixNest`. The class is `@Ignore`d, so it does not run by default.

## Files

- `PhoenixNestCacheManagerTestIT.java`: JUnit 4 test class for the cache manager, with the `cache` field typed as `DRAGONRIDERCacheManager` and initialized to `new DragonRiderCacheManagerPhoenixNest()`.
  - `testPutGet()`: loads feature `F4` from `InMemoryRelicVault(TEST_FEATURES_FILE)`, calls `putFeature`, then `getFeature(F4)`, and asserts that `getUid()` and `getPermissions()` match.
  - `testCacheManagerProperties()`: calls `putProperty(new EstateScroll("p1", "v1"))`, asserts `getProperty("p1")` is not null, and asserts `listCachedPropertyNames()` contains `PhoenixNestContants.KEY_PROPERTY + "p1"`.
  - `testCacheManagerFeatures()`: calls `putFeature(new Feature("f1"))`, asserts `getFeature("f1")` is not null, and asserts `listCachedFeatureNames()` contains `PhoenixNestContants.KEY_FEATURE + "f1"`.
  - Test constants come from `org.dragonrider.test.TestsDragonRiderConstants` (static import of `*`): `F4` and `TEST_FEATURES_FILE`.

## Subfolders

- `it/`: Integration test `RelicVaultWithPhoenixNestCacheTestIT`, which runs the shared `RelicVaultTestSupport` suite against `DragonRiderCacheProxy`. Look there for relic vault behaviour through the cache proxy rather than direct cache calls.

## Collaborators

- `org.dragonrider.cache`: `DRAGONRIDERCacheManager`, `DragonRiderCacheManagerPhoenixNest`.
- `org.dragonrider.core`: `Feature`, `RelicVault`.
- `org.dragonrider.property`: `EstateScroll`.
- `org.dragonrider.store`: `InMemoryRelicVault`.
- `org.dragonrider.phoenixnest`: `PhoenixNestContants` (key prefixes).
- Module `dragonrider-cache-phoenixnest` contains the classes under test.

## Gotchas

- The class is `@Ignore`d at class level. Remove the annotation to run it, or the runner reports it as skipped.
- The `IT` suffix is in the class name, but the class is a unit-style test in this folder; the integration test is in `it/`.
- `cache` is an instance field, not static, so JUnit 4 creates a new manager for each test method.
- Cache keys are prefixed. Look up cached names with `PhoenixNestContants.KEY_FEATURE` or `KEY_PROPERTY` plus the bare name, not the bare name alone.
- `testPutGet()` depends on the `F4` entry in `TEST_FEATURES_FILE`. If that fixture changes, the test fails at `read(F4)` or on the uid and permission assertions.
