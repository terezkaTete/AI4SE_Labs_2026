# java

This folder is the Java test source root (`src/test/java`) of the `dragon-rider-store-goblin-vault` module. It has no test classes of its own. All test code lives in the package tree under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level test package `org`. Holds no tests itself and leads to `org/dragonrider/`, the root of the `org.dragonrider` test package. Read it to find the package layout, then follow it to the tests.

## Gotchas

- Tests are not in this folder. Work starts in `org/dragonrider/goblinvault/`, so read that folder's AGENTS.md before changing anything there.
- The GOBLINVAULT tests are annotated `@Ignore`, so `mvn test` skips them.
- Running the GOBLINVAULT tests needs a live GOBLINVAULT instance at the hard-coded host `goblinvault`, port `2181`.
- Shared base classes (`EventRepositoryTestSupport`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`) are used by the GOBLINVAULT tests. They are not described in the files provided for this folder, so find them in the test tree before editing those tests.
