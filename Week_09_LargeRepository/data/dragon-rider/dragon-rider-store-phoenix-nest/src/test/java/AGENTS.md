# java

This folder is the Java test source root for the `dragon-rider-store-phoenix-nest` module. It contains no test classes directly. The tests live in the `org/` package tree, which mirrors the main source packages.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level package directory for the test sources. It holds no test classes itself. Go to `org/dragonrider/` for the `cache/` and `store/` test packages. See `org/AGENTS.md`.

## Gotchas

- Test classes must stay under `org/dragonrider/...` so their packages match the main source packages they test.
- Many tests are disabled with `@Ignore`. Examples include the class-level `@Ignore` on `cache/PhoenixNestCacheManagerTestIT` and the `@Ignore` annotations under `store/it/`. Remove the annotation to run a test.
- Shared helpers (`TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`) are imported from `org.dragonrider.test`. That package is not in this tree, so search the other test source roots for it.
- The store tests' `@After` cleanup deletes all properties or features in the configured store and destroys the connection pool. Run them only against a disposable PhoenixNest instance.
- Store configuration is referenced only by file name (`"test-dragonrider-features.xml"`, `"dragonrider.xml"`). Those files and the connection settings are not defined in this tree.
