# store

Test sources for the `org.dragonrider.store` package. This folder has no test classes of its own. The store integration tests for the PhoenixNest-backed stores are in the `it/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `it/`: Integration tests for `PropertyStorePhoenixNest` and `RelicVaultPhoenixNest`, plus an empty `EventRepositoryTestIT` placeholder. Look here for PhoenixNest store tests. Read `it/AGENTS.md` for class details.

## Gotchas

- All tests under `it/` are currently disabled with `@Ignore`. Remove it to run them.
- The shared base classes `org.dragonrider.test.propertystore.PropertyStoreTestSupport` and `org.dragonrider.test.store.RelicVaultTestSupport` are not in this tree. Their `testedStore` and `dragonrider` fields and the per-test init calls are defined there.
- Store configuration is referenced only by file name: `"test-dragonrider-features.xml"` (property store) and `"dragonrider.xml"` (relic vault). The files and PhoenixNest connection settings are not defined in this folder.
- The `@After` cleanup in each test deletes all properties or features in the configured store and destroys the connection pool. Point these tests only at a disposable instance, and do not reuse a store instance across tests.
