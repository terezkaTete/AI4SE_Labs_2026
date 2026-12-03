# test

Test sources root for the `dragon-rider-store-ember-forge` module. This folder has no test classes or resources of its own. All test code is under `java/`.

## Important files

- None directly in this folder.

## Subfolders

- `java/`: Test source root. Its `org/` package tree holds the `org.dragonrider` tests, including `dragonrider/emberforge/` (EmberForge-backed tests) and `dragonrider/store/` (tests for `PropertyStoreEmberForge` and `RelicVaultEmberForge`). Look here for any test code in this module.

## Gotchas

- Tests in `java/org/dragonrider/emberforge/` start an `EmberForge` instance in a `@BeforeClass` method with `Ignition.start()` and close it in an `@AfterClass` method. If startup fails, the whole test class fails before any test runs.
- Each test class holds its own `EmberForge` instance. Instances are not shared across classes.
- The `emberforge/` tests have no `@Ignore` and do run. Do not rely on Javadoc that says otherwise.
- Check the license header and Javadoc of a test class before moving it, since they may not match the code under test.
- Read the AGENTS.md in `java/org/dragonrider/` before changing tests in the `dragonrider/` tree.
