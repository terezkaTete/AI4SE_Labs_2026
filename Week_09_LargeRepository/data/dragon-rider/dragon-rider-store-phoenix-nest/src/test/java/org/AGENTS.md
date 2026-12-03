# org

This folder is the top-level package directory of the `dragonrider-store-phoenix-nest` test sources, under `org/`. It has no test classes of its own. All tests sit under `org/dragonrider/`.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root of the `org.dragonrider` test tree. It holds no test classes itself. Go here to find the `cache/` and `store/` test packages, which mirror the main source packages. Read `dragonrider/AGENTS.md` for details.

## Gotchas

- Package path: test classes must stay under `org/dragonrider/...` so they match the main source packages they test.
- Most tests in the tree are disabled with `@Ignore`. Examples are the class-level `@Ignore` on `cache/PhoenixNestCacheManagerTestIT` and the `@Ignore` annotations under `store/it/`. Remove the annotation to run a test.
- Shared helpers such as `TestsDragonRiderConstants`, `PropertyStoreTestSupport`, and `RelicVaultTestSupport` are imported from `org.dragonrider.test`. That package is not in this tree, so search the other test source roots.
- The store tests' `@After` cleanup deletes all properties or features in the configured store and destroys the connection pool. Run them only against a disposable PhoenixNest instance.
- Store configuration is referenced only by file name (`"test-dragonrider-features.xml"`, `"dragonrider.xml"`). Those files and the connection settings are not defined in this tree.
