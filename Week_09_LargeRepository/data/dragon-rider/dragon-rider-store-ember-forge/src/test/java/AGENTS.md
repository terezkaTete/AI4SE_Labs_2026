# java

Root of the test sources for the `dragon-rider-store-ember-forge` module. This folder holds no test classes directly. Its only content is the `org/` package tree, which contains the tests for `org.dragonrider`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Package root for the test sources under `org/`. It has no classes of its own and groups the `dragonrider/` tests, including the EmberForge-backed tests in `dragonrider/emberforge/` and the `store/` tests for `PropertyStoreEmberForge` and `RelicVaultEmberForge`. Look here when working on tests for `org.dragonrider`.

## Gotchas

- Tests under `org/dragonrider/emberforge/` start an `EmberForge` instance in a `@BeforeClass` method with `Ignition.start()` and close it in an `@AfterClass` method. If startup fails, the whole test class fails before any test runs.
- Each test class holds its own `EmberForge` instance. Instances are not shared across classes.
- Do not rely on Javadoc claims that tests are skipped. The `emberforge/` tests have no `@Ignore` and do run.
- Check the license header and Javadoc of a test class before moving it, since they may not match the code under test.
- Details of the `dragonrider/` tree are in its own AGENTS.md file, which was not provided here. Read that file before changing those tests.
