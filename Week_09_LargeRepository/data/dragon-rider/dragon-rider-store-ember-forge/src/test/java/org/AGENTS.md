# org

Package-level folder for the test sources of the `dragon-rider-store-ember-forge` module under the `org` path. It contains no test classes itself and only groups the `dragonrider` package tests.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test source root for the `org.dragonrider` package. It has no classes of its own. Look here for the EmberForge-backed tests in `emberforge/`, including `CacheManagerEmberForgeTest` and the `store/` tests for `PropertyStoreEmberForge` and `RelicVaultEmberForge`.

## Gotchas

- Test classes under `dragonrider/emberforge/` start an `EmberForge` instance in a `@BeforeClass` method (`Ignition.start()`) and close it in an `@AfterClass` method. If startup fails, the whole class fails before any test runs. See `dragonrider/AGENTS.md`.
- Each test class holds its own `EmberForge` instance. Instances are not shared across classes.
- Do not rely on Javadoc claims that tests are skipped. The `emberforge/` tests have no `@Ignore` and do run.
- Check the license header and Javadoc of a test class before moving it, since they may not match the code under test.
