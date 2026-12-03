# dragonrider

Test source root for the `org.dragonrider` package in the `dragon-rider-store-ember-forge` module. This folder has no test classes of its own. It groups the EmberForge-backed test packages.

## Files

- None directly in this folder. The test classes are in `emberforge/`.

## Subfolders

- `emberforge/`: JUnit 4 tests for the EmberForge-backed JCache `CacheManager`. `CacheManagerEmberForgeTest` runs the shared `AbstractCacheManagerJUnitTest` suite against `DragonRiderCacheManagerEmberForge`. It also contains `store/`, which has store-level tests for `PropertyStoreEmberForge` and `RelicVaultEmberForge`. Look there for any EmberForge test.

## Gotchas

- Test classes under this folder share one lifecycle pattern: an `EmberForge` instance is started in a `@BeforeClass` method (`Ignition.start()`) and closed in an `@AfterClass` method. A failure in startup fails the whole class before any test runs.
- Each test class holds its own `EmberForge` instance. Instances are not shared across classes.
- Do not rely on Javadoc claims that tests are skipped. The `emberforge/` tests have no `@Ignore` and do run.
- Check the module's license header and the Javadoc of a test class before moving it, since they may not match the code under test.
