# dragonrider

This folder is the root of the `org.dragonrider` test tree in the `dragonrider-store-phoenix-nest` module. It holds no test classes itself. The tests live in the package subfolders, which mirror the main source packages.

## Files

- None directly in this folder.

## Subfolders

- `cache/`: JUnit 4 test for `DragonRiderCacheManagerPhoenixNest` (package `org.dragonrider.cache`). Look here for cache manager put/get behaviour. Read `cache/AGENTS.md` for details.
- `store/`: Test sources for `org.dragonrider.store`. It has no test classes of its own. Its `it/` subfolder holds the integration tests for `PropertyStorePhoenixNest` and `RelicVaultPhoenixNest`. Look here for PhoenixNest store tests. Read `store/AGENTS.md` for details.

## Gotchas

- Most tests in this tree are disabled with `@Ignore`. The class-level `@Ignore` on `cache/PhoenixNestCacheManagerTestIT` and the `@Ignore` annotations under `store/it/` skip them unless you remove the annotation.
- Tests here import shared helpers from `org.dragonrider.test` (for example `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`). Those sources are not in this folder tree, so look for them elsewhere in the test source roots.
- The store `@After` cleanup deletes all properties or features in the configured store and destroys the connection pool. Run these tests only against a disposable PhoenixNest instance.
- Store configuration is referenced only by file name (`"test-dragonrider-features.xml"`, `"dragonrider.xml"`). Those files and the connection settings are not defined in this tree.
